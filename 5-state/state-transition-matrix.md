# State Transition Matrix

| Current State | Event / Trigger | Next State | Expected System Behavior |
| :--- | :--- | :--- | :--- |
| Unverified | Verify | Verified | Account verified; standard transactions allowed |
| Unverified | Violation | Suspended | Account suspended; restricted actions blocked |
| Unverified | AdminAction | Closed | Account closed |
| Unverified | Deposit / Withdraw / Transfer | Unverified | Blocked / rejected (`false`) until verified |
| Verified | Violation | Suspended | Account suspended; withdrawal and transfer blocked |
| Verified | AdminAction | Closed | Account closed; transactions blocked |
| Verified | Deposit / Withdraw / Transfer | Verified | Allowed (within balance/rules); balance updated |
| Suspended | Appeal | Verified | Restored to `Verified`; withdrawal and transfer enabled again |
| Suspended | AdminAction | Closed | Account closed |
| Suspended | Withdraw / Transfer | Suspended | Illegal action; blocked (`false`), balance unchanged |
| Suspended | View Statement / Balance | Suspended | Allowed (view-only access) |
| Closed | Deposit / Withdraw / Transfer | Closed | Illegal action; blocked (`false`), balance unchanged |
| Closed | Appeal / Verify | Closed | Rejected (`false`); account remains `Closed` |
| Closed | View Statement / Balance | Closed | Allowed (view-only access)[cite: 2, 4, 14, 23, 27] |