# State Model Note

## What the state tests verify

The `Account` class follows the banking account lifecycle. Its status changes only through valid lifecycle events, and each status allows only the financial operations defined by the state model.

## Lifecycle rules

- Register creates a new account in the Unverified state.
- AdminVerify moves Unverified to Verified.
- AdminReject moves Unverified to Closed.
- Violation moves Verified to Suspended.
- AdminClose moves Verified or Suspended to Closed.
- Appeal moves Suspended to Verified.
- Closed is terminal: no further lifecycle transitions or financial transactions are allowed. Viewing a statement remains allowed as a read-only action.

Any event that is invalid in the current state returns `false` and leaves the status unchanged. KYC verification and appeal-fee checks are outside the `Account` class and are not covered by these unit tests.

## Financial operations by state

- Unverified: deposits, withdrawals, and transfers are rejected.
- Verified: valid deposits, withdrawals, and transfers are allowed. Transfers to a Closed account are rejected.
- Suspended: deposits, withdrawals, and transfers are rejected because the account is view-only.
- Closed: deposits, withdrawals, and transfers are rejected.

Statement viewing is a read-only UI action. The `Account` class has no statement-view method, so statement viewing is not covered by these unit tests.

## Implementation

The [lifecycle Account](../src/main/java/banking/state/Account.java) in `banking.state` is separate from the transaction exercise in `banking`, which permits suspended deposits. The lifecycle class provides `adminVerify()`, `adminReject()`, `violation()`, `adminClose()`, `appeal()`, `transfer()`, and `getStatus()`. Deposits and withdrawals are allowed only while Verified. Direct status changes through `setStatus()` are not exposed; status changes use the lifecycle methods above.

## Test result

All 16 tests in the `StateTransitionTest` JUnit 5 class passed. The run finished with exit code 0.
