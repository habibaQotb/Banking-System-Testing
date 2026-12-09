# State Model Note

## 1. Model

The state model is based on the state diagram given in the project specification, extended with the transitions from the written transition list that the diagram does not show:

- `Verify`: Unverified → Verified
- `Appeal`: Suspended → Verified

The diagram's `Appeal` transition from Closed to Suspended is kept, so Closed is not a final state.

## 2. Assumptions

The specification does not say from which states `Violation` and `AdminAction` can happen. These three transitions are assumptions of this project:

- `Violation`: Verified → Suspended
- `AdminAction`: Unverified → Closed
- `AdminAction`: Verified → Closed

Repeating an event that already took effect (`Violation` on a Suspended account, `AdminAction` on a Closed account) is illegal and must be rejected.

## 3. Implementation

The given `Account` class only had `deposit()`, `withdraw()`, `getBalance()` and `setStatus()`. As the TA advised, the missing methods were implemented and then tested instead of being marked as not testable: `verify()`, `suspend()`, `appeal()`, `close()`, `transfer()` and `getStatus()`. `deposit()` and `withdraw()` are unchanged.
