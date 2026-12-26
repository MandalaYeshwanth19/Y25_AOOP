# Case Study 5 — GateKeeper Access & MatchBook Billing
## Question A — 5 marks: Double-tap idempotency
Composite key (2.5M): concatenate cardId, terminalId and floor(timestampMillis / 3000). Example: card C1, gate G1, timestamps 30000 and 31000 both produce C1|G1|10. Enforce uniqueness in the store.

Atomic state guard (2.5M): the first tap creates one durable payment intent and proceeds with debit. A duplicate finds PROCESSING, SETTLEMENT_PENDING or SETTLED and returns the corresponding existing clearance/result without charging again. In production, distinguish not-yet-approved PROCESSING from a committed clearance; enforce eligibility and balance before offline approval. The fixed time bucket can miss two taps spanning a bucket boundary; a rolling three-second deduplication guard or unique terminal intent ID is preferable if all rapid double-taps must be deduplicated.

## Question B — 8 marks: Circuit breaker
See Main.java, CircuitBreaker.
- allowRequest(nowMillis) (3M): CLOSED accepts. OPEN rejects immediately until 10000 ms have elapsed since opening. Then transition to HALF_OPEN and allow exactly one recovery probe; other calls fail fast.
- onSuccess() (2M): reset consecutiveFailures to zero and transition CLOSED.
- onFailure(nowMillis) (3M): increment count. At five failures or a failed HALF_OPEN probe, transition OPEN and record the opening time.

## Question C — 8 marks: 500-tap failure trace
| Phase | Taps | Behaviour |
|---|---|---|
| Detection (2.5M) | 1–5 | Each reaches the simulated 500 ms deadline; fifth transient failure opens circuit. |
| Protection (3M) | 6–500 | Bank invocation is rejected immediately; atomically save local WalletDebit and SETTLEMENT_PENDING outbox event, then emit provisional clearance. |
| Recovery (2.5M) | After cool-down and restored bank | HALF_OPEN probe succeeds, circuit closes. Replay pending debits with original keys and mark each settled when acknowledged. |

495 subsequent requests are offline-approved without contacting the bank. Also retain the first five uncertain intents: they may have been processed remotely. The code persists and eventually reconciles all 500 distinct taps. The breaker decision itself is fail-fast; durable local writes still take time. The no-loss design depends on local durable storage and bank idempotency, not merely on having a breaker.

## Question D — 4 marks: End-to-end resilience
| Mechanism | Failure prevented or reduced |
|---|---|
| Sealed failure taxonomy | Unclear mixing of expected failures and programmer defects |
| Timeout-unknown state | Premature rejection and double billing on an ambiguous response |
| Idempotency key | Duplicate debit on retries or repeat taps |
| Jittered retry budget | Synchronized retry storms and excessive amplification |
| Circuit breaker | Cascading worker starvation from dead dependencies |
| Transactional outbox | Lost settlement events from non-atomic dual writes |

Each correct mapping earns 0.5M; integrated architecture earns 1M. Flow:

GateKeeper tap → MatchBook validates request + deduplication key → atomic local wallet debit/outbox → bounded bank call through breaker → confirmed or provisional clearance → asynchronous, idempotent settlement.

Main.java uses a simulated bank outage, logical timestamps, a file-backed local snapshot and 500 unique taps. It illustrates the breaker and settlement flow without real card balances, real bank connections or physical gate hardware. In a production design, offline approvals must have a risk policy and spending limits, transactional unique constraints, auditable durable storage and an idempotent bank; bounded jittered retries use a shared budget, while persistent outbox work is rescheduled. See LedgerPay for the separate retry-budget implementation.
