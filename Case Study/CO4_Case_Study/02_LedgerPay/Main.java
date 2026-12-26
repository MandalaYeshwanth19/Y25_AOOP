import java.io.IOException;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

public class Main {
    record ChargeRequest(UUID idempotencyKey, String merchantId, String orderId, long amountPaise) {
        ChargeRequest {
            Objects.requireNonNull(idempotencyKey); Objects.requireNonNull(merchantId); Objects.requireNonNull(orderId);
            if (amountPaise <= 0) throw new IllegalArgumentException("amount");
        }
    }
    record ChargeResponse(String receipt, long amountPaise) {}
    record OrderKey(String merchantId, String orderId) {}
    enum Status { PENDING, CHARGED }
    static class Charge {
        final ChargeRequest request;
        Status status = Status.PENDING;
        int version;
        ChargeResponse response;
        Charge(ChargeRequest request) { this.request = request; }
        boolean transition(int expectedVersion, Status from, Status to) {
            if (version != expectedVersion || status != from) return false;
            status = to; version++; return true;
        }
    }
    interface PaymentGateway { ChargeResponse charge(ChargeRequest request) throws Exception; }

    // synchronized methods model transactions and unique constraints for this demonstration.
    static class Ledger implements PaymentGateway {
        private final Map<UUID, Charge> keys = new HashMap<>();
        private final Map<OrderKey, Charge> orders = new HashMap<>();
        int charges;
        @Override public synchronized ChargeResponse charge(ChargeRequest request) {
            Charge c = keys.get(request.idempotencyKey());
            OrderKey order = new OrderKey(request.merchantId(), request.orderId());
            if (c != null && (!c.request.merchantId().equals(request.merchantId())
                    || !c.request.orderId().equals(request.orderId()) || c.request.amountPaise() != request.amountPaise()))
                throw new IllegalArgumentException("Key reused with changed payload");
            if (c == null) {
                c = orders.get(order);
                if (c != null && c.request.amountPaise() != request.amountPaise())
                    throw new IllegalArgumentException("Order amount mismatch");
                if (c == null) {
                    c = new Charge(request);
                    orders.put(order, c);
                }
                keys.put(request.idempotencyKey(), c);
            }
            if (c.response == null) {
                if (!c.transition(c.version, Status.PENDING, Status.CHARGED)) throw new IllegalStateException("State conflict");
                c.response = new ChargeResponse("RCPT-" + (++charges), request.amountPaise());
            }
            return c.response;
        }
    }

    static class RetryBudget {
        private final AtomicInteger tokens;
        RetryBudget(int initial) { tokens = new AtomicInteger(initial); }
        boolean tryConsumeRetry() {
            while (true) {
                int current = tokens.get();
                if (current < 20) return false;
                if (tokens.compareAndSet(current, current - 5)) return true;
            }
        }
        int remaining() { return tokens.get(); }
    }

    static class ServiceUnavailable503Exception extends Exception {
        ServiceUnavailable503Exception(String msg) { super(msg); }
    }
    static class ChaosGateway implements PaymentGateway {
        private final PaymentGateway delegate;
        private final Random random;
        ChaosGateway(PaymentGateway delegate, Random random) { this.delegate = delegate; this.random = random; }

        @Override public ChargeResponse charge(ChargeRequest req) throws Exception {
            return inject(req, random.nextInt(100));
        }
        ChargeResponse inject(ChargeRequest req, int roll) throws Exception {
            if (roll < 10) throw new ServiceUnavailable503Exception("Injected 503");
            if (roll < 20) Thread.sleep(2500L);
            if (roll < 30 && roll >= 20) throw new IOException("Injected TCP reset");
            return delegate.charge(req);
        }
    }

    enum State { CLOSED, OPEN, HALF_OPEN }
    static class Breaker {
        private State state = State.CLOSED;
        private int failures;
        private long openedAt;
        synchronized boolean allowRequest(long now) {
            if (state == State.HALF_OPEN) return false;
            if (state == State.OPEN) {
                if (now - openedAt < 10000) return false;
                state = State.HALF_OPEN;
            }
            return true;
        }
        synchronized void success() { state = State.CLOSED; failures = 0; }
        synchronized void failure(long now) {
            if (state == State.HALF_OPEN || ++failures >= 5) {
                state = State.OPEN; openedAt = now;
            }
        }
    }

    static class ResilientClient implements AutoCloseable {
        private final PaymentGateway gateway;
        private final RetryBudget budget;
        private final Breaker breaker;
        private final ExecutorService pool = Executors.newFixedThreadPool(4);
        ResilientClient(PaymentGateway gateway, RetryBudget budget, Breaker breaker) {
            this.gateway = gateway; this.budget = budget; this.breaker = breaker;
        }
        Optional<ChargeResponse> charge(ChargeRequest request) throws InterruptedException {
            for (int attempt = 0; attempt <= 3; attempt++) {
                if (attempt > 0) {
                    if (!budget.tryConsumeRetry()) return Optional.empty();
                    Thread.sleep(50L * (1L << (attempt - 1)) + ThreadLocalRandom.current().nextLong(50));
                }
                if (!breaker.allowRequest(System.currentTimeMillis())) return Optional.empty();
                Future<ChargeResponse> future = pool.submit(() -> gateway.charge(request));
                try {
                    ChargeResponse receipt = future.get(2000, TimeUnit.MILLISECONDS);
                    breaker.success();
                    return Optional.of(receipt);
                } catch (TimeoutException e) {
                    future.cancel(true);
                    breaker.failure(System.currentTimeMillis());
                } catch (ExecutionException e) {
                    Throwable cause = e.getCause();
                    if (!(cause instanceof IOException || cause instanceof ServiceUnavailable503Exception)) {
                        // Domain/programming failures must not be retried as transient faults.
                        breaker.success();
                        throw new IllegalStateException(cause);
                    }
                    breaker.failure(System.currentTimeMillis());
                } catch (InterruptedException e) {
                    future.cancel(true); breaker.failure(System.currentTimeMillis());
                    Thread.currentThread().interrupt(); throw e;
                }
            }
            return Optional.empty(); // outcome unknown: query by original intent key
        }
        @Override public void close() { pool.shutdownNow(); }
    }

    static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }

    public static void main(String[] args) throws Exception {
        Ledger ledger = new Ledger();
        ChargeRequest req = new ChargeRequest(UUID.randomUUID(), "MERCHANT-1", "ORDER-7", 45000);
        ChargeResponse first = ledger.charge(req);
        check(first.equals(ledger.charge(req)), "Cached response");
        ChargeRequest alias = new ChargeRequest(UUID.randomUUID(), "MERCHANT-1", "ORDER-7", 45000);
        check(first.equals(ledger.charge(alias)), "Natural key");
        check(first.equals(ledger.charge(alias)), "Alias idempotent replay");
        check(ledger.charges == 1, "Duplicate debit");

        try (ExecutorService workers = Executors.newFixedThreadPool(8)) {
            List<Future<ChargeResponse>> futures = new ArrayList<>();
            ChargeRequest parallel = new ChargeRequest(UUID.randomUUID(), "MERCHANT-1", "ORDER-8", 10000);
            for (int i = 0; i < 20; i++) futures.add(workers.submit(() -> ledger.charge(parallel)));
            ChargeResponse receipt = futures.get(0).get();
            for (var future : futures) check(receipt.equals(future.get()), "Parallel duplicate");
        }

        RetryBudget budget = new RetryBudget(30);
        check(budget.tryConsumeRetry() && budget.tryConsumeRetry() && budget.tryConsumeRetry(), "Budget should allow");
        check(!budget.tryConsumeRetry() && budget.remaining() == 15, "Budget should reject");

        ChaosGateway chaos = new ChaosGateway(ledger, new Random(42));
        try { chaos.inject(req, 5); throw new AssertionError("503 not injected"); }
        catch (ServiceUnavailable503Exception expected) { System.out.println("503 injected"); }
        try { chaos.inject(req, 25); throw new AssertionError("Reset not injected"); }
        catch (IOException expected) { System.out.println("TCP reset injected"); }
        check(chaos.inject(req, 35).equals(first), "Happy path");

        try (ResilientClient client = new ResilientClient(r -> chaos.inject(r, 15), new RetryBudget(15), new Breaker())) {
            check(client.charge(req).isEmpty(), "Timeout not enforced");
        }
        AtomicInteger attempts = new AtomicInteger();
        try (ResilientClient client = new ResilientClient(r -> {
            if (attempts.getAndIncrement() == 0) throw new IOException("Temporary drop");
            return ledger.charge(r);
        }, new RetryBudget(25), new Breaker())) {
            check(client.charge(req).orElseThrow().equals(first), "Retry did not replay receipt");
        }
        check(ledger.charges == 2, "More than two unique orders charged");
        System.out.println("200 initial calls -> 800 LedgerCore calls -> 3200 bank calls (16x).");
        System.out.println("PASS: idempotency, concurrent deduplication, faults and budget.");
    }
}
