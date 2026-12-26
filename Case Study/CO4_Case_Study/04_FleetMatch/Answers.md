# Case Study 4 — FleetMatch Dispatch & HeraldQ Notifications
## Question A — 5 marks: Hidden failures and idempotency
Missing connection/read timeouts can leave application threads blocked indefinitely on network resources without any thrown exception. Empty catch blocks discard diagnostics and may misrepresent a failed request as successful. Log useful context, metrics and error categories instead of swallowing errors (3M).
An idempotent rideRequestId and atomic ASSIGNED transition prevent two dispatches if a delayed first request finishes after a retry. Both requests resolve to the same assignment, not two drivers (2M).

## Question B — 8 marks: Bounded retries and timeout
See Main.java, EtaService.fetchEtaWithTimeoutAndRetry.
- Enforce a 500 ms timeout using CompletableFuture.orTimeout; cancel the task as a best-effort measure (3M). Configure actual HTTP/socket deadlines in production, since interruption does not guarantee stopping network work.
- For a maximum of maxRetries + 1 attempts, retry only transient I/O or timeout failures. Use exponential backoff with jitter: 50 * 2^attempt + random(20..79) ms, stopping if the breaker opens or the thread is interrupted (3M).
- Use sealed EtaResult: EtaAvailable(seconds) or EtaUnavailable(reason) (2M). Return an explicit result instead of hiding failure.

## Question C — 8 marks: Incidents without stack traces
Three common causes (4.5M total):
1. Worker or connection-pool starvation: threads wait on scarce resources or socket reads without immediately throwing exceptions.
2. Silent exception swallowing or repeated fast-throw optimizations: exceptions may be caught without logs or repeated exceptions may lack a normal full stack trace.
3. Stop-the-world garbage collection or CPU saturation: application execution is paused or delayed without an ordinary application exception.

Circuit breaker + bulkhead (3.5M): dedicate up to 20 concurrent workers to ETA calls and fail fast when full. If a 200-thread capacity is partitioned this way, 180 remain available for unrelated workloads such as notifications. After five consecutive 500 ms transient failures, the ETA circuit opens. Calls stop until the cool-down and a HALF_OPEN probe; a successful probe restores service. Observe pool utilization, queue size, latency, GC and failure metrics.

## Question D — 4 marks: Graceful fallback
Use local latitude/longitude and the Haversine formula (2M):
```
a = sin²(Δlat/2) + cos(lat1) * cos(lat2) * sin²(Δlon/2)
d = 6371 * 2 * atan2(sqrt(a), sqrt(1-a))   // km
ETA(seconds) = ceil(d / 18 * 3600)       // illustrative rain-adjusted 18 km/h
```
Angles must be radians. There is no remote network call. Label the rider display **Approximate ETA** (not a live routing estimate); refresh asynchronously when the dependency recovers (2M). Haversine is straight-line distance, so road distance and traffic may differ.

Main.java isolates ETA calls in a dedicated bounded executor, models the delayed remote service, opens the breaker, computes a local estimate, and illustrates asynchronous refresh. It simulates HeraldQ isolation rather than implementing a separate notification service.
