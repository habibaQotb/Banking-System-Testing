# State Transition Matrix

Registration is represented by the constructor. The matrix lists all 16 combinations of the four source trigger strings and the four states.

| Current state | Trigger | Next state | Expected behavior |
|---|---|---|---|
| [Initial] | Register (constructor) | Unverified | Creates the account |
| Unverified | Verify | Verified | Accepted; status changes |
| Unverified | Violation | Unverified | Ignored; status unchanged |
| Unverified | AdminAction | Closed | Accepted; AdminReject path |
| Unverified | Appeal | Unverified | Ignored; status unchanged |
| Verified | Verify | Verified | Ignored; status unchanged |
| Verified | Violation | Suspended | Accepted; status changes |
| Verified | AdminAction | Closed | Accepted; AdminClose path |
| Verified | Appeal | Verified | Ignored; status unchanged |
| Suspended | Verify | Suspended | Ignored; status unchanged |
| Suspended | Violation | Suspended | Ignored; status unchanged |
| Suspended | AdminAction | Closed | Accepted; status changes |
| Suspended | Appeal | Verified | Accepted; status changes |
| Closed | Verify | Closed | Ignored; status unchanged |
| Closed | Violation | Closed | Ignored; status unchanged |
| Closed | AdminAction | Closed | No state change; already Closed |
| Closed | Appeal | Closed | Ignored; status unchanged |

## Coverage

- State coverage: 4 of 4 states (100%)
- Event coverage: Register plus four `updateStatus()` trigger strings (5 of 5, 100%)
- Accepted path coverage: Registration plus six state-trigger transitions (7 of 7, 100%)
- No-change state-trigger coverage: 10 of 10 combinations (100%)
