# State-Based Testing: Test Cases

Ten JUnit 5 tests in `AccountStateTest.java`. `@BeforeEach` creates an Unverified account with a balance of 500.0, and each test moves it to the state it needs. Balances are compared with a tolerance of 0.01.

| ID | JUnit Test Method | Initial State | Sequence of Actions | Expected Result |
|---|---|---|---|---|
| ST-01 | `verifyMovesUnverifiedToVerified` | Unverified | `verify()`, `deposit(100.0)` | verify true, status Verified, deposit true, balance 600.0 |
| ST-02 | `violationMovesToSuspendedAndBlocksWithdraw` | Unverified | `suspend()`, `withdraw(50.0)` | suspend true, status Suspended, withdraw false, balance 500.0 |
| ST-03 | `appealMovesSuspendedBackToVerified` | Unverified, then Suspended | `suspend()`, `appeal()`, `withdraw(50.0)` | appeal true, status Verified, withdraw true, balance 450.0 |
| ST-04 | `adminActionClosesAccountAndBlocksDeposit` | Verified | `verify()`, `close()`, `deposit(100.0)` | close true, status Closed, deposit false, balance 500.0 |
| ST-05 | `suspendedBlocksTransferAndClosedAppealReturnsToSuspended` | Verified, then Suspended, then Closed | `verify()`, `suspend()`, `transfer(receiver, 50.0)`, `close()`, `appeal()` | transfer false, balance 500.0, appeal true, status Suspended |
| ST-06 | `transferToClosedAccountIsRejected` | Verified sender, Closed receiver (100.0) | `verify()`, `transfer(closedReceiver, 50.0)` | transfer false, sender 500.0, receiver 100.0 |
| ST-07 | `suspendRejectedWhenAlreadySuspended` | Unverified, then Suspended | `suspend()`, `suspend()` | second suspend false, status Suspended |
| ST-08 | `closeRejectedWhenAlreadyClosed` | Unverified, then Closed | `close()`, `close()` | second close false, status Closed |
| ST-09 | `adminActionClosesUnverifiedAccount` | Unverified | `close()` | close true, status Closed |
| ST-10 | `illegalTransitionsAreRejectedAndStateUnchanged` | Created directly in each state | `appeal()` on Unverified and Verified, `verify()` on Verified, Suspended and Closed, `suspend()` on Closed | every call false, status unchanged |

## Coverage

- **State:** 4 of 4 states (100%).
- **Event:** 4 of 4 events (100%).
- **Transition:** 8 of 8 legal transitions (100%).
- **Rejected transitions:** 8 of 8 (100%).
