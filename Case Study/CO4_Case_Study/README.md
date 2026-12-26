# CO4 Case Study Solutions
**25CS2205E — Advanced Object Oriented Programming**

Module M4: Failure as a First-Class Design Concern

Each folder includes a self-contained Java implementation (`Main.java`) and an exam-style written solution (`Answers.md`) for Questions A–D (25 marks total per case).

| Case | Topic | Concepts |
|---|---|---|
| 01_WayPoint | Urban mobility and parking | Result types, timeouts, idempotency, backoff, circuit breaker, deferred settlement |
| 02_LedgerPay | Payment switch | Four idempotency techniques, CAS retry budget, 30% chaos, retry storm |
| 03_SeatLock | Event/transit booking | Transactional outbox, duplicate event handling, compensating saga |
| 04_FleetMatch | Dispatch and notifications | Timeout, retry, bulkhead, breaker, Haversine fallback |
| 05_GateKeeper | Access and billing | Composite tap key, breaker, offline approval, durable recovery |

## Run with Java 21
Install a JDK 21 and ensure `java -version` reports version 21 or later. Extract the ZIP. In a terminal, open any individual case-study folder and run:

```
java Main.java
```

Alternatively:

```
javac Main.java
java Main
```

In IntelliJ IDEA, open the individual case-study folder, configure JDK 21, and run the `main` method. Each case is separate; do not compile all five Main classes together in one default package.

All demos run without third-party dependencies. Each prints a PASS message after checking its main requirements. Timing, generated UUIDs, and jitter may vary. Each scenario uses illustrative sample data instead of accessing real UPI, Kafka, PostgreSQL, or services. Cases 1, 3 and 5 use temporary local atomic file snapshots to illustrate outbox persistence; the fake banks, broker, saga orchestrator, circuit breaker and other external services are in-process simulations. They are not production payment systems and do not provide distributed ACID or real financial settlement. Production improvements and assumptions are explained in the written answers.

## Source
CO4_Case_Studies.docx (provided course case-study material). The Java programs are independent educational implementations of the specified patterns, with self-tests and sample scenarios.
