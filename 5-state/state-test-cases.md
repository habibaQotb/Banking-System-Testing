# State-Based Testing: Test Cases

Twelve JUnit 5 tests in `AccountStateTest.java`. `@BeforeEach` creates an Unverified account with a balance of 500.0, and each test moves it to the state it needs. Balances are compared with a tolerance of 0.01.

| ID | Test Method | Initial State | Actions | Expected Result |
|---|---|---|---|---|
| ST-01 | `registerCreatesUnverifiedAccount` | New account | create `Account(500.0, "Unverified")` | status Unverified, balance 500.0 |
| ST-02 | `adminVerifyMovesUnverifiedToVerified` | Unverified | `adminVerify()`, `deposit(100.0)` | true, status Verified, deposit true, balance 600.0 |
| ST-03 | `adminRejectMovesUnverifiedToClosed` | Unverified | `adminReject()`, `deposit(100.0)` | true, status Closed, deposit false, balance 500.0 |
| ST-04 | `violationMovesVerifiedToSuspendedAndBlocksWithdrawAndTransfer` | Verified | `violation()`, `withdraw(50.0)`, `transfer(receiver, 50.0)` | true, status Suspended, withdraw and transfer false, balances unchanged |
| ST-05 | `adminCloseMovesVerifiedToClosed` | Verified | `adminClose()` | true, status Closed |
| ST-06 | `appealMovesSuspendedBackToVerified` | Suspended | `appeal()`, `withdraw(50.0)` | true, status Verified, withdraw true, balance 450.0 |
| ST-07 | `adminCloseMovesSuspendedToClosed` | Suspended | `adminClose()`, `withdraw(50.0)` | true, status Closed, withdraw false, balance 500.0 |
| ST-08 | `closedIsTerminalAndBlocksEverything` | Closed | deposit, withdraw, transfer and all 5 events | every call false, status Closed, balance 500.0 |
| ST-09 | `transferToClosedAccountIsRejected` | Verified sender, Closed receiver | `transfer(closedReceiver, 50.0)` | false, sender 500.0, receiver 100.0 |
| ST-10 | `illegalEventsFromUnverifiedAreRejected` | Unverified | `violation()`, `adminClose()`, `appeal()` | all false, status Unverified |
| ST-11 | `illegalEventsFromVerifiedAreRejected` | Verified | `adminVerify()`, `adminReject()`, `appeal()` | all false, status Verified |
| ST-12 | `illegalEventsFromSuspendedAreRejected` | Suspended | `adminVerify()`, `adminReject()`, `violation()` | all false, status Suspended |

## Coverage

- State: 4 of 4 states (100%)
- Event: 6 of 6 events (100%)
- Transition: 7 of 7 transitions (100%)
- Rejected transitions: 14 of 14 (100%)
