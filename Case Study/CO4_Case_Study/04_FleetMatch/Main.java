import java.io.IOException;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import java.util.function.LongSupplier;

public class Main {
    sealed interface EtaResult permits EtaAvailable, EtaUnavailable {}
    record EtaAvailable(int seconds) implements EtaResult {}
    record EtaUnavailable(String reason) implements EtaResult {}
    record EtaDisplay(int seconds, String label) {}
    record Location(double latitude, double longitude) {}

    interface RemoteEtaApi { int getSeconds(String driverId) throws Exception; }

    static final class DispatchService {
        final ConcurrentMap<String, String> assigned = new ConcurrentHashMap<>();
        String dispatch(String requestId, String driverId) {
            Objects.requireNonNull(requestId); Objects.requireNonNull(driverId);
            return assigned.computeIfAbsent(requestId, id -> driverId);
        }
    }

    enum State { CLOSED, OPEN, HALF_OPEN }
    static final class Breaker {
        private State state = State.CLOSED;
        private int failures;
        private long openedAt;
        synchronized boolean allow(long now) {
            if (state == State.HALF_OPEN) return false;
            if (state == State.OPEN) {
                if (now - openedAt < 10_000) return false;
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
        synchronized void abandonProbe() {
            if (state == State.HALF_OPEN) state = State.OPEN;
        }
        synchronized State state() { return state; }
    }

    static final class EtaService implements AutoCloseable {
        final RemoteEtaApi remote;
        final LongSupplier clock;
        final Breaker breaker = new Breaker();
        // Dedicated max-20 worker pool, no queue: notification traffic is isolated.
        final ExecutorService bulkhead = new ThreadPoolExecutor(
                20, 20, 0, TimeUnit.MILLISECONDS, new SynchronousQueue<>(),
                new ThreadPoolExecutor.AbortPolicy());

        EtaService(RemoteEtaApi remote) { this(remote, System::currentTimeMillis); }
        EtaService(RemoteEtaApi remote, LongSupplier clock) { this.remote = remote; this.clock = clock; }

        EtaResult fetchEtaWithTimeoutAndRetry(String driverId, int maxRetries) {
            Objects.requireNonNull(driverId);
            if (maxRetries < 0 || maxRetries > 10) throw new IllegalArgumentException("maxRetries");
            for (int attempt = 0; attempt <= maxRetries; attempt++) {
                if (!breaker.allow(clock.getAsLong())) return new EtaUnavailable("Circuit open");
                CompletableFuture<Integer> result = new CompletableFuture<>();
                Future<?> task;
                try {
                    task = bulkhead.submit(() -> {
                        try { result.complete(remote.getSeconds(driverId)); }
                        catch (Exception e) { result.completeExceptionally(e); }
                    });
                } catch (RejectedExecutionException e) {
                    breaker.abandonProbe();
                    return new EtaUnavailable("ETA bulkhead full");
                }
                try {
                    int seconds = result.orTimeout(500, TimeUnit.MILLISECONDS).get();
                    breaker.success();
                    return new EtaAvailable(seconds);
                } catch (InterruptedException e) {
                    task.cancel(true); breaker.abandonProbe();
                    Thread.currentThread().interrupt();
                    return new EtaUnavailable("Interrupted");
                } catch (ExecutionException e) {
                    task.cancel(true); // best-effort interruption; actual HTTP client needs socket timeout as well
                    Throwable cause = e.getCause();
                    if (!(cause instanceof TimeoutException || cause instanceof IOException)) {
                        breaker.abandonProbe();
                        throw new IllegalStateException("Unexpected ETA failure", cause);
                    }
                    breaker.failure(clock.getAsLong());
                    System.out.println("ETA attempt " + (attempt + 1) + " failed: " + cause.getClass().getSimpleName());
                    if (attempt == maxRetries || breaker.state() == State.OPEN)
                        return new EtaUnavailable("ETA unavailable after " + (attempt + 1) + " attempts");
                    try {
                        Thread.sleep(50L * (1L << attempt) + ThreadLocalRandom.current().nextLong(20, 80));
                    } catch (InterruptedException ie) {
                        Thread.currentThread().interrupt();
                        return new EtaUnavailable("Interrupted");
                    }
                }
            }
            return new EtaUnavailable("No estimate");
        }

        @Override public void close() { bulkhead.shutdownNow(); }
    }

    static int approximateEta(Location from, Location to, double speedKmh) {
        if (speedKmh <= 0) throw new IllegalArgumentException("speed");
        double dLat = Math.toRadians(to.latitude() - from.latitude());
        double dLon = Math.toRadians(to.longitude() - from.longitude());
        double lat1 = Math.toRadians(from.latitude()), lat2 = Math.toRadians(to.latitude());
        double a = Math.pow(Math.sin(dLat / 2), 2)
                + Math.cos(lat1) * Math.cos(lat2) * Math.pow(Math.sin(dLon / 2), 2);
        a = Math.max(0, Math.min(1, a));
        double km = 6371 * 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        return (int) Math.ceil(km / speedKmh * 3600);
    }
    static EtaDisplay display(EtaResult result, Location from, Location to) {
        if (result instanceof EtaAvailable available) return new EtaDisplay(available.seconds(), "Live ETA");
        return new EtaDisplay(approximateEta(from, to, 18), "Approximate ETA");
    }

    static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }

    public static void main(String[] args) throws Exception {
        DispatchService dispatch = new DispatchService();
        check(dispatch.dispatch("R1", "D1").equals(dispatch.dispatch("R1", "D2")), "Duplicate dispatch");
        check(dispatch.assigned.size() == 1, "One assignment expected");
        AtomicInteger calls = new AtomicInteger();
        AtomicLong clock = new AtomicLong(1000);
        try (EtaService eta = new EtaService(driver -> {
            if (calls.incrementAndGet() <= 5) Thread.sleep(1500);
            return 180;
        }, clock::get)) {
            EtaResult result = eta.fetchEtaWithTimeoutAndRetry("D1", 4);
            check(result instanceof EtaUnavailable && eta.breaker.state() == State.OPEN, "Circuit should open");
            check(eta.fetchEtaWithTimeoutAndRetry("D1", 2) instanceof EtaUnavailable && calls.get() == 5, "Fail fast");
            System.out.println(display(result, new Location(17.385, 78.4867), new Location(17.42, 78.45)));
            // Advance the simulated breaker clock through its cool-down and probe asynchronously.
            clock.addAndGet(10_000);
            CompletableFuture<EtaResult> refresh = CompletableFuture.supplyAsync(() ->
                    eta.fetchEtaWithTimeoutAndRetry("D1", 0));
            check(refresh.get() instanceof EtaAvailable && eta.breaker.state() == State.CLOSED, "Refresh failed");
            System.out.println("Refreshed: " + refresh.get());
        }
        System.out.println("PASS: timeout, retry, breaker, idempotent dispatch and local fallback.");
    }
}
