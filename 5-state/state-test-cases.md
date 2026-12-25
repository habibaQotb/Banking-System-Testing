# State-Based Testing: Test Cases

The `AccountStateTest` JUnit 5 class contains 16 tests. `@BeforeEach` creates an Unverified account with a balance of 500.0. Tests move the account to the required state before performing actions. Balance comparisons use a tolerance of 0.01.

| ID | Test Method | Initial State | Actions | Expected Result |
|---|---|---|---|---|
| ST-01 | `registerCreatesUnverifiedAccount` | New account | Create `Account(500.0, "Unverified")` | Status Unverified; balance 500.0 |
| ST-02 | `adminVerifyMovesUnverifiedToVerified` | Unverified | `adminVerify()`, `deposit(100.0)` | Verification succeeds; status Verified; deposit succeeds; balance 600.0 |
| ST-03 | `adminRejectMovesUnverifiedToClosed` | Unverified | `adminReject()`, `deposit(100.0)` | Rejection succeeds; status Closed; deposit fails; balance 500.0 |
| ST-04 | `violationMovesVerifiedToSuspendedAndBlocksWithdrawAndTransfer` | Verified | `violation()`, `withdraw(50.0)`, `transfer(receiver, 50.0)` | Violation succeeds; status Suspended; withdrawal and transfer fail; balances unchanged |
| ST-05 | `adminCloseMovesVerifiedToClosed` | Verified | `adminClose()` | Close succeeds; status Closed |
| ST-06 | `appealMovesSuspendedBackToVerified` | Suspended | `appeal()`, `withdraw(50.0)` | Appeal succeeds; status Verified; withdrawal succeeds; balance 450.0 |
| ST-07 | `adminCloseMovesSuspendedToClosed` | Suspended | `adminClose()`, `withdraw(50.0)` | Close succeeds; status Closed; withdrawal fails; balance 500.0 |
| ST-08 | `closedIsTerminalAndBlocksEverything` | Closed | Deposit, withdrawal, transfer, and all five lifecycle events | Every call returns false; status remains Closed; balance remains 500.0 |
| ST-09 | `transferToClosedAccountIsRejected` | Verified sender, Closed receiver | `transfer(closedReceiver, 50.0)` | Transfer fails; sender remains 500.0; receiver remains 100.0 |
| ST-10 | `illegalEventsFromUnverifiedAreRejected` | Unverified | `violation()`, `adminClose()`, `appeal()` | All return false; status remains Unverified |
| ST-11 | `illegalEventsFromVerifiedAreRejected` | Verified | `adminVerify()`, `adminReject()`, `appeal()` | All return false; status remains Verified |
| ST-12 | `illegalEventsFromSuspendedAreRejected` | Suspended | `adminVerify()`, `adminReject()`, `violation()` | All return false; status remains Suspended |
| ST-13 | `unverifiedBlocksAllTransactions` | Unverified | `deposit(50.0)`, `withdraw(50.0)`, `transfer(receiver, 50.0)` | All return false; both balances and status remain unchanged |
| ST-14 | `suspendedBlocksDepositWithdrawAndTransfer` | Suspended | `deposit(50.0)`, `withdraw(50.0)`, `transfer(receiver, 50.0)` | All return false; both balances and status remain unchanged |
| ST-15 | `verifiedAllowsDepositWithdrawAndTransfer` | Verified | `deposit(100.0)`, `withdraw(50.0)`, `transfer(receiver, 25.0)` | All succeed; sender balance 525.0; receiver balance 125.0 |
| ST-16 | `verifiedWithdrawRejectsZeroAndNegativeAmounts` | Verified | `withdraw(0.0)`, `withdraw(-1.0)` | Both return false; balance remains 500.0 |

## Coverage

- State coverage: 4 of 4 states (100%)
- Event coverage: 6 of 6 events (100%)
- Valid transition coverage: 7 of 7 transitions (100%)
- Rejected transition coverage: 14 of 14 combinations (100%)

All 16 tests passed in JUnit 5; the process finished with exit code 0.

