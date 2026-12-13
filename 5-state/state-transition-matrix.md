# State Transition Matrix

## State and event (20 combinations: 6 legal, 14 rejected)

| Current State | Event | Next State | Expected Outcome |
|---|---|---|---|
| Unverified | AdminVerify | Verified | Accepted (true) |
| Unverified | AdminReject | Closed | Accepted (true) |
| Unverified | Violation | Unverified | Rejected (false) |
| Unverified | AdminClose | Unverified | Rejected (false) |
| Unverified | Appeal | Unverified | Rejected (false) |
| Verified | AdminVerify | Verified | Rejected (false) |
| Verified | AdminReject | Verified | Rejected (false) |
| Verified | Violation | Suspended | Accepted (true) |
| Verified | AdminClose | Closed | Accepted (true) |
| Verified | Appeal | Verified | Rejected (false) |
| Suspended | AdminVerify | Suspended | Rejected (false) |
| Suspended | AdminReject | Suspended | Rejected (false) |
| Suspended | Violation | Suspended | Rejected (false) |
| Suspended | AdminClose | Closed | Accepted (true) |
| Suspended | Appeal | Verified | Accepted (true) |
| Closed | AdminVerify | Closed | Rejected (false), terminal |
| Closed | AdminReject | Closed | Rejected (false), terminal |
| Closed | Violation | Closed | Rejected (false), terminal |
| Closed | AdminClose | Closed | Rejected (false), terminal |
| Closed | Appeal | Closed | Rejected (false), terminal |

## Operations allowed in each state

| State | Deposit | Withdraw | Transfer | View statement |
|---|---|---|---|---|
| Unverified | Rejected | Rejected | Rejected | Allowed |
| Verified | Allowed | Allowed | Allowed (rejected if the receiver is Closed) | Allowed |
| Suspended | Not specified | Rejected | Rejected | Allowed |
| Closed | Rejected | Rejected | Rejected | Allowed |

Rejected operations return `false` and leave the balance unchanged. View statement has no method in `Account`, so it is not part of the automated tests.
