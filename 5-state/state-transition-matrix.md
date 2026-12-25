# State Transition Matrix

## State and event combinations

There are 20 state/event combinations: 6 valid transitions and 14 rejected transitions. Register is the initial event that creates an Unverified account.

| Current State | Event | Next State | Expected Outcome |
|---|---|---|---|
| Unverified | AdminVerify | Verified | Accepted (`true`) |
| Unverified | AdminReject | Closed | Accepted (`true`) |
| Unverified | Violation | Unverified | Rejected (`false`); state unchanged |
| Unverified | AdminClose | Unverified | Rejected (`false`); state unchanged |
| Unverified | Appeal | Unverified | Rejected (`false`); state unchanged |
| Verified | AdminVerify | Verified | Rejected (`false`); already Verified |
| Verified | AdminReject | Verified | Rejected (`false`); state unchanged |
| Verified | Violation | Suspended | Accepted (`true`) |
| Verified | AdminClose | Closed | Accepted (`true`) |
| Verified | Appeal | Verified | Rejected (`false`); nothing to appeal |
| Suspended | AdminVerify | Suspended | Rejected (`false`); state unchanged |
| Suspended | AdminReject | Suspended | Rejected (`false`); state unchanged |
| Suspended | Violation | Suspended | Rejected (`false`); already Suspended |
| Suspended | AdminClose | Closed | Accepted (`true`) |
| Suspended | Appeal | Verified | Accepted (`true`) |
| Closed | AdminVerify | Closed | Rejected (`false`); Closed is terminal |
| Closed | AdminReject | Closed | Rejected (`false`); Closed is terminal |
| Closed | Violation | Closed | Rejected (`false`); Closed is terminal |
| Closed | AdminClose | Closed | Rejected (`false`); Closed is terminal |
| Closed | Appeal | Closed | Rejected (`false`); Closed is terminal |

## Operations allowed in each state

| State | Deposit | Withdraw | Transfer | View statement |
|---|---|---|---|---|
| Unverified | Rejected | Rejected | Rejected | Allowed |
| Verified | Allowed | Allowed | Allowed, unless the receiver is Closed | Allowed |
| Suspended | Rejected | Rejected | Rejected | Allowed |
| Closed | Rejected | Rejected | Rejected | Allowed |

Rejected financial operations return `false` and leave the balance unchanged. Statement viewing is read-only and has no method in `Account`, so it is not part of these automated tests.
