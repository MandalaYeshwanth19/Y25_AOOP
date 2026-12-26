import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;

public class Main {
    record Booking(String id, String seat) {
        Booking { Objects.requireNonNull(id); Objects.requireNonNull(seat); }
    }
    record OutboxEvent(String eventId, String bookingId) {}

    // One snapshot represents one local transaction. Single process demonstration.
    static final class Store {
        final Path file;
        Store(Path file) { this.file = file; }
        synchronized Properties load() throws IOException {
            Properties p = new Properties();
            if (Files.exists(file)) try (InputStream in = Files.newInputStream(file)) { p.load(in); }
            return p;
        }
        synchronized void commit(Properties p) throws IOException {
            Path tmp = Files.createTempFile(file.getParent(), "seatlock-", ".tmp");
            try {
                try (FileOutputStream out = new FileOutputStream(tmp.toFile())) {
                    p.store(out, "Atomic local transaction"); out.getFD().sync();
                }
                Files.move(tmp, file, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
            } finally { Files.deleteIfExists(tmp); }
        }

        synchronized String confirmSeatBooking(Booking booking) throws IOException {
            Properties p = load();
            String key = "booking." + booking.id();
            String existing = p.getProperty(key);
            if (existing != null) {
                if (!existing.equals(booking.seat())) throw new IllegalArgumentException("Conflicting booking");
                return p.getProperty("bookingEvent." + booking.id());
            }
            String eventId = UUID.randomUUID().toString();
            p.setProperty(key, booking.seat());
            p.setProperty("bookingStatus." + booking.id(), "CONFIRMED");
            p.setProperty("bookingEvent." + booking.id(), eventId);
            p.setProperty("pending." + eventId, booking.id());
            commit(p); // Booking and OutboxEvent committed together.
            return eventId;
        }
        synchronized List<OutboxEvent> pending() throws IOException {
            Properties p = load();
            List<OutboxEvent> events = new ArrayList<>();
            for (String key : p.stringPropertyNames()) if (key.startsWith("pending."))
                events.add(new OutboxEvent(key.substring(8), p.getProperty(key)));
            return events;
        }
        synchronized void markSent(OutboxEvent e) throws IOException {
            Properties p = load();
            p.remove("pending." + e.eventId());
            p.setProperty("sent." + e.eventId(), e.bookingId());
            commit(p);
        }
        synchronized boolean handleBookingConfirmed(OutboxEvent event) throws IOException {
            Properties p = load();
            if (p.containsKey("processed." + event.eventId())) return false;
            p.setProperty("processed." + event.eventId(), event.bookingId());
            p.putIfAbsent("pass." + event.bookingId(), "QR-" + event.bookingId());
            // The pass and deduplication marker are both local writes.
            commit(p);
            return true;
        }
    }

    static final class Broker {
        final List<OutboxEvent> messages = new ArrayList<>();
        void publish(OutboxEvent event) { messages.add(event); }
    }
    static void relay(Store database, Broker broker, boolean simulateCrash) throws IOException {
        for (OutboxEvent event : database.pending()) {
            broker.publish(event);
            if (simulateCrash) {
                System.out.println("Relay stopped after publish, before marking SENT.");
                return;
            }
            database.markSent(event);
        }
    }

    static final class SeatService {
        final Map<String,String> seats = new HashMap<>();
        synchronized void reserve(String seat, String booking) {
            String existing = seats.putIfAbsent(seat, booking);
            if (existing != null && !existing.equals(booking)) throw new IllegalStateException("Seat unavailable");
        }
        synchronized void release(String seat, String booking) {
            seats.remove(seat, booking); // never release another booking's seat
        }
    }
    static final class PaymentService {
        final Map<String,Long> captures = new HashMap<>();
        final Map<String,Long> refunds = new HashMap<>();
        boolean loseRefundResponse = true;
        synchronized void capture(String booking, long fare) {
            Long previous = captures.putIfAbsent(booking, fare);
            if (previous != null && previous != fare) throw new IllegalArgumentException("Conflicting capture");
        }
        synchronized void refund(String booking, long fare) throws IOException {
            if (!Objects.equals(captures.get(booking), fare)) throw new IllegalStateException("No matching capture");
            Long previous = refunds.putIfAbsent(booking, fare);
            if (previous != null && previous != fare) throw new IllegalArgumentException("Conflicting refund");
            if (loseRefundResponse) {
                loseRefundResponse = false;
                throw new IOException("Refund committed; acknowledgement lost");
            }
        }
    }

    enum SagaState { NEW, RESERVED, CAPTURED, REFUND_PENDING, RELEASE_PENDING, COMPENSATED }
    static final class Saga {
        final SeatService seats;
        final PaymentService payments;
        final String booking, seat;
        final long fare;
        SagaState state = SagaState.NEW;

        Saga(SeatService seats, PaymentService payments, String booking, String seat, long fare) {
            this.seats = seats; this.payments = payments; this.booking = booking; this.seat = seat; this.fare = fare;
        }

        void start() {
            seats.reserve(seat, booking);
            state = SagaState.RESERVED;
            System.out.println("T1: seat " + seat + " reserved");
            payments.capture(booking, fare);
            state = SagaState.CAPTURED;
            System.out.println("T2: fare captured, " + fare + " paise");
            // Demonstration: operator definitively rejects due to maintenance.
            System.out.println("T3: registration failed (RouteMaintenanceError)");
            state = SagaState.REFUND_PENDING;
        }

        boolean compensateOnce() {
            if (state == SagaState.REFUND_PENDING) {
                try {
                    payments.refund(booking, fare);
                    state = SagaState.RELEASE_PENDING;
                    System.out.println("C2: refund acknowledged");
                } catch (IOException e) {
                    System.out.println("C2 pending: acknowledgement lost, retry same refund key");
                    return false;
                }
            }
            if (state == SagaState.RELEASE_PENDING) {
                seats.release(seat, booking);
                state = SagaState.COMPENSATED;
                System.out.println("C1: seat released");
            }
            return state == SagaState.COMPENSATED;
        }
    }

    static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }

    public static void main(String[] args) throws Exception {
        Path dir = Files.createTempDirectory("seatlock-");
        Store db = new Store(dir.resolve("booking.properties"));
        Store issuer = new Store(dir.resolve("issuer.properties"));
        String id = db.confirmSeatBooking(new Booking("B101", "A12"));
        check(id.equals(db.confirmSeatBooking(new Booking("B101", "A12"))), "Duplicate booking");
        Broker broker = new Broker();
        relay(db, broker, true);
        relay(new Store(db.file), broker, false);
        check(broker.messages.size() == 2 && db.pending().isEmpty(), "At-least-once delivery");
        AtomicInteger issued = new AtomicInteger();
        for (OutboxEvent e : broker.messages) if (issuer.handleBookingConfirmed(e)) issued.incrementAndGet();
        check(issued.get() == 1 && new Store(issuer.file).load().containsKey("pass.B101"), "Duplicate QR pass");

        SeatService seats = new SeatService();
        PaymentService payments = new PaymentService();
        Saga saga = new Saga(seats, payments, "B102", "A12", 45000);
        saga.start();
        check(!saga.compensateOnce() && seats.seats.containsKey("A12"), "Release before refund acknowledgement");
        check(saga.compensateOnce(), "Compensation retry failed");
        check(payments.refunds.size() == 1 && payments.refunds.get("B102") == 45000L && seats.seats.isEmpty(), "Compensation wrong");
        System.out.println("PASS: atomic outbox, duplicate event handling and reverse compensation.");
    }
}
