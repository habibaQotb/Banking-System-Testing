# State Diagram Discrepancy Note

## 1. Why the Diagrams Differ
- The project PDF contains two state diagrams alongside a transition list and state-action rules.
- Per TA Mario's instructions, the first diagram is excluded in favor of using the second state diagram (`Unverified`, `Verified`, `Suspended`, `Closed`, including `Appeal` from `Suspended` to `Verified`) and merging in the transitions written on it (`Verify -> Verified`, `Violation -> Suspended`, `AdminAction -> Closed`, and `Appeal -> Verified (from Suspended)`).

## 2. Merged Model Used for Testing
- **States:** `Unverified`, `Verified`, `Suspended`, `Closed`.
- **Transitions:** `Verify`, `Violation`, `Appeal`, `AdminAction`.
- **State-Gated Actions:** Deposit, withdrawal, transfer, and view-only access checked across states, with any missing methods implemented before testing rather than marked as not testable[cite: 2, 4, 14, 23, 27].