# Case Study 3 — SeatLock Event & Transit Booking
## Question A — 5 marks: Transactional outbox
- Dual write (2M): a local DB and Kafka do not share one ordinary ACID commit. DB-first failure can lose a booking event; broker-first failure followed by database rollback creates a phantom booking.
- Outbox (2M): save Booking and OutboxEvent in the same local transaction. A relay reads committed pending events, publishes and marks them SENT after acknowledgement. If the relay continues retrying successfully, delivery is at least once.
- Idempotent consumer (1M): a relay crash after publication but before marking SENT can redeliver the same eventId. The consumer must atomically deduplicate that event and perform its local business effect.

## Question B — 8 marks: Implementation
Main.java implements Store.confirmSeatBooking (4M): atomically persists a confirmed booking and a PENDING outbox event. The relay publishes the event before marking it SENT.
Store.handleBookingConfirmed (4M): checks processed eventId and atomically writes both the processed marker and QR pass, so duplicate events cannot issue another pass.

Production SQL sketch: enforce PRIMARY KEY(event_id) for processed_events. Within one transaction, attempt INSERT INTO processed_events ... ON CONFLICT DO NOTHING; issue a local QR-pass record only if the insert succeeded. A remote QR provider needs its own idempotent key or a further outbox; an external side effect cannot be rolled back by a local DB alone.

## Question C — 8 marks: Saga and compensation
| Step | Operation | Result |
|---|---|---|
| T1 | Reserve seat A12 | OK |
| T2 | Capture Rs. 450 fare (45000 paise) | OK |
| T3 | Register with transit operator | FAIL: RouteMaintenanceError |
| C2 | Refund Rs. 450 with same refund key | Reverses T2 |
| C1 | Release only the seat held by this booking | Reverses T1 |

Reverse-order compensation (4M): C2 must complete before C1 in this scenario. A saga consists of separate local transactions rather than one distributed rollback.

Idempotency and retries (4M): if refund acknowledgement is lost, the orchestrator retains REFUND_PENDING and retries the same refund key. Without this, a duplicate request could refund Rs. 450 twice. Releasing an already released seat must be a no-op, and releasing a seat assigned to another customer must be prevented. Permanently failed compensations need durable tracking, alerting and manual resolution, not silent abandonment.

## Question D — 4 marks: Polling vs. CDC
| Approach | Benefits | Drawbacks |
|---|---|---|
| Polling publisher (2M) | Simple SQL-based relay, easy to implement | Polling interval adds delay; frequent indexed queries and locks may add database load |
| WAL log tailing / CDC (2M) | Reads committed changes asynchronously with less production-table query load, often lower delay | Needs connector infrastructure (e.g. Debezium), monitoring, log retention and operational expertise |

For a small project, use polling. For high throughput or stringent event-delivery latency, evaluate CDC.

Main.java runs local atomic snapshots instead of SQL/Kafka. It simulates a relay crash and checks duplicate-safe ticket issuance. The saga demonstration models a definitive operator failure and a lost refund acknowledgement; production must also persist the saga state and retry schedule across restarts and reconcile ambiguous operator outcomes.
