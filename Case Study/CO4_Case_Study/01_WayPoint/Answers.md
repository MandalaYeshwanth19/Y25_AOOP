# Case Study 1 — WayPoint Urban Mobility & Parking
## Question A — 5 marks: Failure taxonomy and idempotency
1. **Idempotency (2M):** A checkout is given a unique key such as TicketId + exitAttemptSeq. The bank stores the key, amount and receipt atomically. Repeated requests for the same logical checkout reuse the key, return the original receipt and do not debit twice. A key reused with a different amount must be rejected.
2. **Failure classification (2M):**
   - Expected domain outcome: insufficient balance; return `Result.Err(InsufficientBalance)`.
   - Programmer error: null ticket ID; fail fast using `Objects.requireNonNull`.
   - Transient infrastructure failure: UPI gateway timeout; retry safely, using the same key.
3. **Result type (1M):** `Result<ExitReceipt, WayPointFailure>` makes expected errors explicit in the method's return type and avoids using thrown exceptions (and stack-trace overhead) for ordinary domain outcomes. Unexpected defects still use exceptions.

## Question B — 8 marks: Retry and result implementation
See `Main.java`: Result (Ok/Err), WayPointFailure, WayPointService.settleExit, checkout, and computeBackoffWithJitter.
- Validate the ticket and amount before contacting the bank (2M).
- Return InsufficientBalance on insufficient funds; on a timeout return UpiTimeout without treating the debit as rejected (3M).
- Use bounded retries and capped exponential backoff with jitter (3M):
  `delay = min(2000, 200 * 2^attempt) + random(0..99) ms`.
  Attempts 0, 1, 2, 3: 200–299, 400–499, 800–899, 1600–1699 ms; subsequent attempts use 2000–2099 ms.

## Question C — 8 marks: Timeout ambiguity and breaker
A timeout means the caller received no response during the 3000 ms deadline. The request could be lost before arrival, still be processing, or have completed the debit while the reply was lost. It does not establish rejection (2M).

| Scenario | State | Safe action |
|---|---|---|
| First timeout | OutcomeUnknown / PendingReconciliation | Enqueue status/retry job using original key; do not mark rejected. |
| Retry reaches bank after earlier debit | Confirmed (idempotent hit) | Return same receipt, no second debit; open barrier. |
| Breaker has tripped OPEN | Deferred settlement | Fail fast without waiting for bank; preserve exit-worker threads. |

The trace table earns 3M. Without a breaker, 50 concurrent cars waiting 3000 ms can occupy a 50-thread pool, starving entry gates and slot displays. OPEN sheds load; HALF_OPEN admits a probe; CLOSED resumes normal calls after successful probe (3M).

## Question D — 4 marks: Graceful degradation
- Record ANPR plate, TicketId and fare in a durable local DEFERRED_SETTLEMENT outbox before issuing a provisional exit pass and opening the boom barrier (2M).
- After bank recovery, asynchronously drain the outbox using the original key. Confirm successful payment, remove the processed event; if a definitive refusal is received, flag the unpaid plate for next-entry recovery (2M).

Implementation notes: Main demonstrates a bank that applies the charge before losing its acknowledgement. The demo breaker trips after two timeouts for a short trace, not a universal production threshold. The file-backed outbox can be reopened for reconciliation; a real deployment should persist intent before the initial remote call, track retry schedules and definitive refusals, use bank-side durable idempotency, and atomically integrate the parking database with the outbox. The 3000 ms timeout is modeled by the fake adapter rather than real network I/O. Run Main.java to see both deferred exits settle without duplicate debit.
