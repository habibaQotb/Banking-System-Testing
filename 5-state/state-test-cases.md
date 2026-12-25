# State-Based Test Cases

The test class uses package `banking`. Each test starts with an Unverified account with a balance of 500.0 unless it creates another account. Balance comparisons use a tolerance of 0.01.

| ID | Test method | Initial state | Actions | Expected result |
|---|---|---|---|---|
| ST-01 | `registerStartsUnverified` | New account | Create `Account("A-001", 500.0, "Unverified")` | Status Unverified; balance 500.0 |
| ST-02 | `verifyUnverifiedAccount` | Unverified | `updateStatus("Verify")` | Status becomes Verified |
| ST-03 | `adminActionClosesUnverified` | Unverified | `updateStatus("AdminAction")` | Status becomes Closed |
| ST-04 | `violationSuspendsVerified` | Unverified | Verify, then Violation | Status becomes Suspended |
| ST-05 | `adminActionClosesVerified` | Unverified | Verify, then AdminAction | Status becomes Closed |
| ST-06 | `appealRestoresVerified` | Unverified | Verify, Violation, then Appeal | Status becomes Verified |
| ST-07 | `adminActionClosesSuspended` | Unverified | Verify, Violation, then AdminAction | Status becomes Closed |
| ST-08 | `closedStaysClosed` | Closed | Try all four triggers and financial operations | Triggers do not change status; financial operations return false |
| ST-09 | `rejectTransferToClosed` | Verified sender; Closed receiver | Transfer 50.0 with limit 1000.0 | Transfer returns false; balances unchanged |
| ST-10 | `ignoreInvalidUnverifiedTriggers` | Unverified | Violation, Appeal, and an unknown trigger | Status remains Unverified |
| ST-11 | `ignoreInvalidVerifiedTriggers` | Verified | Repeated Verify, Appeal, and an unknown trigger | Status remains Verified |
| ST-12 | `ignoreInvalidSuspendedTriggers` | Suspended | Verify, repeated Violation, and an unknown trigger | Status remains Suspended |
| ST-13 | `unverifiedTransactionsMatchSource` | Unverified | Deposit 50.0, withdraw 20.0, transfer 30.0 | All succeed; sender 500.0, receiver 130.0 |
| ST-14 | `suspendedTransactionRules` | Suspended | Deposit 50.0, withdraw 50.0, transfer 50.0 | Deposit succeeds; withdrawal and transfer fail; sender 550.0 |
| ST-15 | `verifiedTransactionsSucceed` | Verified | Deposit 100.0, withdraw 50.0, transfer 25.0 | All succeed; sender 525.0, receiver 125.0 |
| ST-16 | `rejectInvalidVerifiedWithdrawals` | Verified | Withdraw 0.0 and -1.0 | Both fail; balance remains 500.0 |

**Run result:** Maven reported 16 tests passed, 0 failures, 0 errors, and 0 skipped for `AccountStateTest`.
