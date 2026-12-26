import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.util.concurrent.ThreadLocalRandom;

public class Main {
    enum State { CLOSED, OPEN, HALF_OPEN }
    enum TapStatus { PROCESSING, SETTLEMENT_PENDING, SETTLED }
    record Tap(String cardId, String terminalId, long timestampMillis, long farePaise) {
        Tap {
            Objects.requireNonNull(cardId); Objects.requireNonNull(terminalId);
            if (cardId.contains("|") || terminalId.contains("|") || timestampMillis < 0 || farePaise <= 0)
                throw new IllegalArgumentException("Invalid tap");
        }
        String key() { return cardId + "|" + terminalId + "|" + Math.floorDiv(timestampMillis, 3000); }
    }
    record Clearance(String key, TapStatus status) {}
    record PendingDebit(String key, long fare) {}
    sealed interface PaymentFailure permits TimeoutUnknown, CircuitOpen, Declined {}
    record TimeoutUnknown(String key) implements PaymentFailure {}
    record CircuitOpen() implements PaymentFailure {}
    record Declined(String reason) implements PaymentFailure {}
    static class BankTimeout extends IOException {}
    enum SettlementResult { CONFIRMED, UNKNOWN, DEFERRED }

    static final class CircuitBreaker {
        private State state = State.CLOSED;
        private int consecutiveFailures;
        private long openedAtMillis;

        synchronized boolean allowRequest(long nowMillis) {
            if (state == State.HALF_OPEN) return false; // at most one probe in flight
            if (state == State.OPEN) {
                if (nowMillis - openedAtMillis < 10_000L) return false;
                state = State.HALF_OPEN;
                return true;
            }
            return true;
        }
        synchronized void onSuccess() {
            consecutiveFailures = 0;
            state = State.CLOSED;
        }
        synchronized void onFailure(long nowMillis) {
            consecutiveFailures++;
            if (state == State.HALF_OPEN || consecutiveFailures >= 5) {
                state = State.OPEN;
                openedAtMillis = nowMillis;
            }
        }
        synchronized State state() { return state; }
    }

    static final class Bank {
        private final Map<String,Long> ledger = new HashMap<>();
        boolean available;
        int calls;
        synchronized void debit(String key, long amount) throws BankTimeout {
            calls++;
            if (!available) throw new BankTimeout(); // represents bounded 500ms timeout; clock is simulated
            Long previous = ledger.putIfAbsent(key, amount);
            if (previous != null && previous != amount) throw new IllegalArgumentException("Key amount mismatch");
        }
        synchronized int settledCount() { return ledger.size(); }
    }

    // Atomic local wallet-debit + outbox snapshot. Only one process accesses this demo store.
    static final class LocalStore {
        final Path file;
        LocalStore(Path file) { this.file = file; }
        synchronized Properties load() throws IOException {
            Properties p = new Properties();
            if (Files.exists(file)) try (InputStream in = Files.newInputStream(file)) { p.load(in); }
            return p;
        }
        synchronized void commit(Properties p) throws IOException {
            Path tmp = Files.createTempFile(file.getParent(), "matchbook-", ".tmp");
            try {
                try (FileOutputStream out = new FileOutputStream(tmp.toFile())) {
                    p.store(out, "Wallet and outbox"); out.getFD().sync();
                }
                Files.move(tmp, file, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
            } finally { Files.deleteIfExists(tmp); }
        }
        synchronized Optional<Clearance> find(Tap tap) throws IOException {
            Properties p = load();
            String status = p.getProperty("status." + tap.key());
            if (status == null) return Optional.empty();
            if (Long.parseLong(p.getProperty("walletDebit." + tap.key())) != tap.farePaise())
                throw new IllegalArgumentException("Conflicting tap");
            return Optional.of(new Clearance(tap.key(), TapStatus.valueOf(status)));
        }
        synchronized Clearance defer(Tap tap) throws IOException {
            Optional<Clearance> existing = find(tap);
            if (existing.isPresent()) return existing.get();
            Properties p = load();
            p.setProperty("walletDebit." + tap.key(), Long.toString(tap.farePaise()));
            p.setProperty("outbox." + tap.key(), Long.toString(tap.farePaise()));
            p.setProperty("status." + tap.key(), TapStatus.SETTLEMENT_PENDING.name());
            commit(p);
            return new Clearance(tap.key(), TapStatus.SETTLEMENT_PENDING);
        }
        synchronized void markSettled(String key) throws IOException {
            Properties p = load();
            if (!p.containsKey("walletDebit." + key)) throw new IllegalStateException("Missing debit");
            p.setProperty("status." + key, TapStatus.SETTLED.name());
            p.remove("outbox." + key);
            commit(p);
        }
        synchronized List<PendingDebit> pending() throws IOException {
            List<PendingDebit> list = new ArrayList<>();
            Properties p = load();
            for (String key : p.stringPropertyNames()) if (key.startsWith("outbox."))
                list.add(new PendingDebit(key.substring(7), Long.parseLong(p.getProperty(key))));
            return list;
        }
    }

    static final class MatchBook {
        final LocalStore store;
        final Bank bank;
        final CircuitBreaker breaker;
        int fastFails;
        MatchBook(LocalStore store, Bank bank, CircuitBreaker breaker) {
            this.store = store; this.bank = bank; this.breaker = breaker;
        }

        synchronized Clearance tap(Tap tap, long now) throws IOException {
            var existing = store.find(tap);
            if (existing.isPresent()) return existing.get(); // duplicate returns prior clearance
            // Durable intent before external call; no gate clearance before local commit.
            Clearance clearance = store.defer(tap);
            SettlementResult result = settle(tap.key(), tap.farePaise(), now);
            if (result == SettlementResult.CONFIRMED) return new Clearance(tap.key(), TapStatus.SETTLED);
            if (result == SettlementResult.DEFERRED) fastFails++;
            return clearance;
        }

        SettlementResult settle(String key, long fare, long now) throws IOException {
            if (!breaker.allowRequest(now)) return SettlementResult.DEFERRED;
            try {
                bank.debit(key, fare);
                breaker.onSuccess();
                store.markSettled(key);
                return SettlementResult.CONFIRMED;
            } catch (BankTimeout e) {
                breaker.onFailure(now);
                return SettlementResult.UNKNOWN;
            }
        }

        void reconcile(long now) throws IOException {
            for (PendingDebit p : store.pending()) {
                if (settle(p.key(), p.fare(), now) != SettlementResult.CONFIRMED) break;
            }
        }

        long backoffWithJitter(int attempt) {
            if (attempt < 0) throw new IllegalArgumentException("attempt");
            return Math.min(2000, 200L * (1L << Math.min(attempt, 4)))
                    + ThreadLocalRandom.current().nextLong(100);
        }
    }

    static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }

    public static void main(String[] args) throws Exception {
        Path dir = Files.createTempDirectory("gatekeeper-");
        LocalStore local = new LocalStore(dir.resolve("wallet.properties"));
        Bank bank = new Bank();
        CircuitBreaker breaker = new CircuitBreaker();
        MatchBook billing = new MatchBook(local, bank, breaker);
        long sampleStart = 30_000;
        Tap first = new Tap("CARD-1", "GATE-1", sampleStart, 5000);
        Clearance a = billing.tap(first, 0);
        Clearance b = billing.tap(new Tap("CARD-1", "GATE-1", sampleStart + 1000, 5000), 10);
        check(a.equals(b) && bank.calls == 1, "Double tap billed");
        for (int i = 2; i <= 500; i++) {
            Clearance c = billing.tap(new Tap("CARD-" + i, "GATE-1", sampleStart, 5000), (i <= 5 ? (i-1)*500L : 2500));
            check(c.status() == TapStatus.SETTLEMENT_PENDING, "Expected deferred clearance");
        }
        check(breaker.state() == State.OPEN && bank.calls == 5 && billing.fastFails == 495, "500-tap trace");
        check(new LocalStore(local.file).pending().size() == 500, "Missing pending debit");
        System.out.println("First 5 taps: bank timeout; breaker OPEN.");
        System.out.println("Next 495 taps: fail fast; provisional clearance.");
        System.out.println("Durable pending debits (including first 5 uncertain outcomes): 500.");
        bank.available = true;
        MatchBook recovered = new MatchBook(new LocalStore(local.file), bank, breaker);
        recovered.reconcile(20_000);
        check(breaker.state() == State.CLOSED && bank.settledCount() == 500, "Recovery not complete");
        check(recovered.store.pending().isEmpty(), "Outbox still pending");
        check(recovered.tap(first, 20_000).status() == TapStatus.SETTLED && bank.settledCount() == 500, "Duplicate after recovery");
        System.out.println("PASS: all 500 unique taps settled once; no pending outbox records.");
    }
}
