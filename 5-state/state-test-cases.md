# State-Based Testing — Test Cases

## 1. Merged State Scope
- Base model: Second state diagram (`Unverified`, `Verified`, `Suspended`, `Closed`, including `Appeal` from `Suspended` to `Verified`)[cite: 4, 14].
- Merged transitions: `Verify -> Verified`, `Violation -> Suspended`, `AdminAction -> Closed`, and `Appeal -> Verified (from Suspended)`, plus state-gated actions (`deposit`, `withdraw`, `transfer`, view-only checks)[cite: 4, 14, 23, 27].

## 2. State Test Cases

| ID | Initial State | Event / Action | Input / Condition | Expected Next State | Expected Result |
| :--- | :--- | :--- | :--- | :--- | :--- |
| ST-01 | Unverified | Verify | Admin verifies account | Verified | Transition succeeds; account becomes Verified[cite: 4, 14, 27] |
| ST-02 | Unverified | Violation | Policy/rule violation | Suspended | Transition succeeds; account becomes Suspended[cite: 4, 14, 27] |
| ST-03 | Verified | Deposit | Valid amount (e.g., `100`) | Verified | Deposit succeeds; balance increases[cite: 4, 18, 23] |
| ST-04 | Verified | Withdraw | Valid amount within balance (e.g., `50`) | Verified | Withdrawal succeeds; balance decreases[cite: 4, 18, 23] |
| ST-05 | Verified | Violation | Policy/rule violation | Suspended | Transition succeeds; account becomes Suspended[cite: 4, 14, 27] |
| ST-06 | Suspended | Withdraw | Attempt withdrawal (e.g., `50`) | Suspended | Blocked (`false`); balance unchanged[cite: 4, 18, 23] |
| ST-07 | Suspended | Transfer | Attempt transfer (e.g., `50`) | Suspended | Blocked (`false`); balances unchanged[cite: 4, 14, 23] |
| ST-08 | Suspended | Appeal | Successful appeal | Verified | Restored to Verified; normal actions allowed again[cite: 4, 14, 27] |
| ST-09 | Verified / Suspended | AdminAction | Admin closes account | Closed | Transition succeeds; account becomes Closed[cite: 4, 14, 27] |
| ST-10 | Closed | Deposit | Attempt deposit (e.g., `100`) | Closed | Blocked (`false`); balance unchanged[cite: 4, 18, 23] |
| ST-11 | Closed | Withdraw | Attempt withdrawal (e.g., `50`) | Closed | Blocked (`false`); balance unchanged[cite: 4, 18, 23] |
| ST-12 | Closed | Appeal | Attempt appeal from Closed | Closed | Rejected (`false`); remains Closed[cite: 4, 14, 23] |