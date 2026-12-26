# Case Study 2 — LedgerPay Payment Switch
## Question A — 5 marks: Four idempotency techniques
| Technique (1M each) | Explanation |
|---|---|
| Client idempotency-key store | UUID per payment intent, store key + canonical request hash + response; replay result on an identical retry and reject changed payload. |
| Natural key + UNIQUE constraint | Database UNIQUE(merchant_id, order_id) prevents concurrent duplicate orders. |
| Optimistic version check | Update only if the stored version equals the expected version; stale writes affect zero rows. |
| State-machine guard | Conditional update PENDING → CHARGED ensures only one processing transition succeeds. |

Best strategy (1M): combine client key with atomic database uniqueness and a state-machine guard to protect retries and concurrent executions. Keep an immutable request fingerprint and receipt.

## Question B — 8 marks: Retry budget and chaos injection
See Main.java: RetryBudget.tryConsumeRetry (4M) uses AtomicInteger and a CAS loop. It denies attempts when the current budget is below 20; each allowed retry consumes five tokens. With 30 initial tokens, retries consume 30 → 25 → 20 → 15, then stop. Production token replenishment should be rate-limited (for example proportional to successful traffic); the demo uses a finite budget.

ChaosGateway.charge (4M) chooses an integer from 0 to 99:
- 0–9: simulated HTTP 503.
- 10–19: delay 2500 ms, exceeding the caller's 2000 ms deadline.
- 20–29: simulated TCP reset.
- 30–99: delegate unchanged.

These are probabilities, not an exact 30 failures per 100 random calls. A delayed bank can still commit if cancellation does not stop processing, so retain the original key for reconciliation. The test uses forced rolls plus concurrent duplicate requests to exercise the branches.

## Question C — 8 marks: Retry storms
Given 200 original requests and three retries at each of two nested layers:
- API gateway to LedgerCore = 200 * (1 + 3) = 800 calls.
- LedgerCore to bank = 800 * (1 + 3) = 3200 calls.
- Amplification = 3200 / 200 = 16× (3M).

Apply three protections (3M):
1. Exponential backoff + jitter spreads synchronized retry attempts.
2. Shared retry budget caps total extra traffic (e.g., 20% beyond original traffic).
3. Circuit breaker opens when repeated faults indicate dependency failure and prevents more calls until a controlled recovery probe.

Why order matters (2M): backoff first dampens spikes; the budget limits aggregate retries; the breaker protects against persistent failure. A breaker alone does not stop retry synchronization and can cause waves of recovery probes across clients. Use bounded, staggered probes and avoid nested retry loops in production.

## Question D — 4 marks: Optimistic healthy path
A distributed lock or remote pre-flight lookup adds one or more round trips to every request, including the healthy 70%; exact overhead depends on the network and workload (2M). Prefer a single atomic INSERT backed by UNIQUE(idempotency_key) and UNIQUE(merchant_id, order_id), returning the receipt if the same intent already exists. Only failures or uncertain outcomes need recovery, preserving healthy-path latency (2M).

Example SQL (production sketch):
```sql
CREATE UNIQUE INDEX charge_intent_key ON charges (idempotency_key);
CREATE UNIQUE INDEX charge_order_key ON charges (merchant_id, order_id);
UPDATE charges SET status = 'CHARGED', version = version + 1
WHERE id = :id AND status = 'PENDING' AND version = :expected_version;
```

The in-memory Java ledger uses synchronized operations to model atomic storage; it is not a real multi-process database. A real payment switch must also propagate the key to the acquiring bank, persist the remote outcome, and reconcile uncertain results. The client enforces bounded retries, a 2000 ms future deadline, jitter and a breaker. Never interpret a timeout as a confirmed rejection.
