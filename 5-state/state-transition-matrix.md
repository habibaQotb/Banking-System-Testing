# State Transition Matrix

## Transitions (state × event)

| Current State | Event / Action | Next State | Expected Outcome |
|---|---|---|---|
| Unverified | Verify | Verified | Accepted (true) |
| Unverified | Violation | Suspended | Accepted (true) |
| Unverified | AdminAction | Closed | Accepted (true) |
| Unverified | Appeal | Unverified | Rejected (false), state unchanged |
| Verified | Verify | Verified | Rejected (false), already verified |
| Verified | Violation | Suspended | Accepted (true) |
| Verified | AdminAction | Closed | Accepted (true) |
| Verified | Appeal | Verified | Rejected (false), nothing to appeal |
| Suspended | Verify | Suspended | Rejected (false), state unchanged |
| Suspended | Violation | Suspended | Rejected (false), already suspended |
| Suspended | AdminAction | Closed | Accepted (true) |
| Suspended | Appeal | Verified | Accepted (true), account is reinstated |
| Closed | Verify | Closed | Rejected (false), state unchanged |
| Closed | Violation | Closed | Rejected (false), state unchanged |
| Closed | AdminAction | Closed | Rejected (false), already closed |
| Closed | Appeal | Suspended | Accepted (true), reopens to Suspended, not Verified |

16 combinations: 8 legal transitions and 8 rejected ones.

## Operations by state

| State | Deposit | Withdraw | Transfer | View statement |
|---|---|---|---|---|
| Unverified | Allowed (given code) | Allowed (given code) | Rejected, only Verified accounts can send | Allowed |
| Verified | Allowed | Allowed | Allowed, but rejected if the receiver is Closed | Allowed |
| Suspended | Allowed (given code) | Rejected | Rejected | Allowed |
| Closed | Rejected | Rejected | Rejected | Allowed |

Rejected operations return `false` and leave the balance unchanged. View statement is read-only and has no method in `Account`, so it is not part of the automated tests.
