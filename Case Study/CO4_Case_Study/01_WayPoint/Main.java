import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.util.concurrent.ThreadLocalRandom;

public class Main {
    sealed interface Result<T,E> permits Ok, Err {}
    record Ok<T,E>(T value) implements Result<T,E> {}
    record Err<T,E>(E error) implements Result<T,E> {}

    sealed interface WayPointFailure permits InsufficientBalance, UpiTimeout, BreakerOpen {}
    record InsufficientBalance(long fare, long balance) implements WayPointFailure {}
    record UpiTimeout(String key, int attempt) implements WayPointFailure {}
    record BreakerOpen(String key) implements WayPointFailure {}
    record ExitReceipt(String key, long farePaise) {}
    static class GatewayTimeoutException extends Exception {}

    static final class UpiAdapter {
        private final Map<String, ExitReceipt> ledger = new HashMap<>();
        private int timeouts;
        int debits;
        UpiAdapter(int timeouts) { this.timeouts = timeouts; }

        synchronized ExitReceipt chargeIdempotent(String key, long fare) throws GatewayTimeoutException {
            ExitReceipt existing = ledger.get(key);
            if (existing != null && existing.farePaise() != fare)
                throw new IllegalArgumentException("Idempotency key reused with another fare");
            if (existing == null) {
                existing = new ExitReceipt(key, fare);
                ledger.put(key, existing);
                debits++;
            }
            if (timeouts > 0) {
                timeouts--;
                throw new GatewayTimeoutException(); // bank committed; response lost
            }
            return existing;
        }
    }

    enum State { CLOSED, OPEN, HALF_OPEN }
    static final class CircuitBreaker {
        State state = State.CLOSED;
        int consecutiveFailures;
        long openedAt;
        synchronized boolean allowRequest(long now) {
            if (state == State.HALF_OPEN) return false;
            if (state == State.OPEN) {
                if (now - openedAt < 10_000) return false;
                state = State.HALF_OPEN;
            }
            return true;
        }
        synchronized void onSuccess() { state = State.CLOSED; consecutiveFailures = 0; }
        synchronized void onFailure(long now) {
            if (state == State.HALF_OPEN || ++consecutiveFailures >= 2) {
                state = State.OPEN;
                openedAt = now;
            }
        }
    }

    record DeferredExit(String key, String plate, long fare, long balance) {}
    // An atomic local snapshot demonstrates the durability boundary of an outbox.
    static final class Outbox {
        final Path file;
        Outbox(Path file) { this.file = file; }
        synchronized Properties load() throws IOException {
            Properties p = new Properties();
            if (Files.exists(file)) try (InputStream in = Files.newInputStream(file)) { p.load(in); }
            return p;
        }
        synchronized void save(Properties p) throws IOException {
            Path tmp = Files.createTempFile(file.getParent(), "outbox-", ".tmp");
            try {
                try (FileOutputStream out = new FileOutputStream(tmp.toFile())) {
                    p.store(out, "Deferred exits"); out.getFD().sync();
                }
                Files.move(tmp, file, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
            } finally { Files.deleteIfExists(tmp); }
        }
        synchronized void put(DeferredExit e) throws IOException {
            Properties p = load();
            String value = e.plate() + "," + e.fare() + "," + e.balance();
            String previous = (String) p.putIfAbsent(e.key(), value);
            if (previous != null && !previous.equals(value)) throw new IllegalArgumentException("Conflicting exit key");
            save(p);
        }
        synchronized List<DeferredExit> pending() throws IOException {
            Properties p = load();
            List<DeferredExit> list = new ArrayList<>();
            for (String key : p.stringPropertyNames()) {
                String[] v = p.getProperty(key).split(",", -1);
                list.add(new DeferredExit(key, v[0], Long.parseLong(v[1]), Long.parseLong(v[2])));
            }
            return list;
        }
        synchronized void remove(String key) throws IOException {
            Properties p = load(); p.remove(key); save(p);
        }
    }

    static final class WayPointService {
        final UpiAdapter upi;
        final CircuitBreaker breaker;
        final Outbox outbox;
        WayPointService(UpiAdapter upi, CircuitBreaker breaker, Outbox outbox) {
            this.upi = upi; this.breaker = breaker; this.outbox = outbox;
        }

        long computeBackoffWithJitter(int attempt) {
            if (attempt < 0) throw new IllegalArgumentException("attempt");
            long exponential = Math.min(2000L, 200L * (1L << Math.min(attempt, 4)));
            return exponential + ThreadLocalRandom.current().nextLong(100);
        }

        Result<ExitReceipt, WayPointFailure> settleExit(String key, long fare, long balance, int attempt, long now) {
            Objects.requireNonNull(key, "ticketId must not be null");
            if (fare <= 0 || balance < 0) throw new IllegalArgumentException("Invalid amount");
            if (balance < fare) return new Err<>(new InsufficientBalance(fare, balance));
            if (!breaker.allowRequest(now)) return new Err<>(new BreakerOpen(key));
            try {
                ExitReceipt receipt = upi.chargeIdempotent(key, fare);
                breaker.onSuccess();
                return new Ok<>(receipt);
            } catch (GatewayTimeoutException ex) {
                breaker.onFailure(now);
                return new Err<>(new UpiTimeout(key, attempt));
            }
        }

        Result<ExitReceipt, WayPointFailure> checkout(DeferredExit e, int maxRetries, long now) throws IOException {
            Objects.requireNonNull(e);
            if (maxRetries < 0) throw new IllegalArgumentException("maxRetries");
            if (e.plate() == null || e.plate().contains(",")) throw new IllegalArgumentException("plate");
            for (int attempt = 0; ; attempt++) {
                var result = settleExit(e.key(), e.fare(), e.balance(), attempt + 1, now);
                if (result instanceof Ok<?,?>) {
                    outbox.remove(e.key());
                    System.out.println("CONFIRMED - barrier open: " + e.key());
                    return result;
                }
                WayPointFailure failure = ((Err<ExitReceipt,WayPointFailure>) result).error();
                if (failure instanceof InsufficientBalance) return result;
                outbox.put(e); // persist uncertainty before retry / provisional clearance
                if (failure instanceof BreakerOpen || breaker.state == State.OPEN)
                    System.out.println("DEFERRED_SETTLEMENT - provisional exit: " + e.plate());
                else System.out.println("OUTCOME_UNKNOWN - reconciliation queued: " + e.key());
                if (!(failure instanceof UpiTimeout) || attempt >= maxRetries || breaker.state == State.OPEN)
                    return result;
                long backoff = computeBackoffWithJitter(attempt);
                try { Thread.sleep(backoff); now += backoff; }
                catch (InterruptedException ex) { Thread.currentThread().interrupt(); return result; }
            }
        }

        void reconcile(long now) throws IOException {
            for (DeferredExit e : outbox.pending()) {
                var result = settleExit(e.key(), e.fare(), e.balance(), 1, now);
                if (result instanceof Ok<?,?>) {
                    outbox.remove(e.key());
                    System.out.println("Reconciled: " + e.key());
                }
            }
        }
    }

    static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }

    public static void main(String[] args) throws Exception {
        Path dir = Files.createTempDirectory("waypoint-");
        Path file = dir.resolve("exits.properties");
        UpiAdapter bank = new UpiAdapter(2);
        CircuitBreaker cb = new CircuitBreaker();
        var svc = new WayPointService(bank, cb, new Outbox(file));
        var first = new DeferredExit("T101:1", "TS09AB1234", 5000, 10000);
        var second = new DeferredExit("T102:1", "TS09AB5678", 3000, 10000);

        check(svc.settleExit("T0:1", 5000, 1000, 1, 0) instanceof Err<?,?>, "Domain rejection");
        try { svc.settleExit(null, 5000, 10000, 1, 0); throw new AssertionError("Null accepted"); }
        catch (NullPointerException expected) { System.out.println("Programmer error detected"); }
        svc.checkout(first, 1, 0);
        check(cb.state == State.OPEN && bank.debits == 1, "Breaker or duplicate debit");
        svc.checkout(second, 0, 1000);
        check(new Outbox(file).pending().size() == 2 && bank.debits == 1, "Outbox or fail-fast");
        var restarted = new WayPointService(bank, cb, new Outbox(file));
        restarted.reconcile(20_000);
        check(cb.state == State.CLOSED && bank.debits == 2, "Recovery failed");
        check(new Outbox(file).pending().isEmpty(), "Outbox not cleared");
        System.out.println("PASS: both exits settled exactly once.");
    }
}
