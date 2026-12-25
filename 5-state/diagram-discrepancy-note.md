# State Model Note

A new account is registered by constructing an `Account` with status `"Unverified"`. The constructor accepts the initial status; it does not assign one automatically.

The TA-supplied `updateStatus(String)` method recognizes four trigger strings:

- `"Verify"`: Unverified → Verified
- `"Violation"`: Verified → Suspended
- `"Appeal"`: Suspended → Verified
- `"AdminAction"`: any state → Closed

`"AdminAction"` is the source-code trigger for both the diagram’s AdminReject path from Unverified and its AdminClose paths from Verified or Suspended. `updateStatus()` returns `void`; tests check the resulting status. A trigger that does not apply to the current state leaves the status unchanged.

## Operations in the supplied source

| State | Deposit | Withdraw | Transfer | View statement |
|---|---|---|---|---|
| Unverified | Allowed for positive amounts | Allowed for positive amounts within balance | Allowed if amount, balance, and transfer limit are valid and receiver is not Closed | Shown in diagram; no Account method |
| Verified | Allowed for positive amounts | Allowed for positive amounts within balance | Allowed if amount, balance, and transfer limit are valid and receiver is not Closed | Shown in diagram; no Account method |
| Suspended | Allowed for positive amounts | Rejected | Rejected | Shown in diagram; no Account method |
| Closed | Rejected | Rejected | Rejected | Shown in diagram; no Account method |

The source exposes `setStatus(String)`, which can change status directly without using `updateStatus()`.
