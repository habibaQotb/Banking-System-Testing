### Task 2 – Mutants

Nine mutants, one change each. M1–M6 are the brief's suggested operators; M7–M9 are extras.

| ID | Original statement | Mutated statement | Defect represented | Input that should detect it |
|---|---|---|---|---|
| M1 | `amount <= 0` (deposit) | `amount < 0` | Off-by-one: zero deposit accepted | `deposit(0)` on Verified |
| M2 | `status.equals("Closed") || amount <= 0` | `amount <= 0` | Closed accounts accept deposits | `deposit(50)` on Closed |
| M3 | `balance += amount` | `balance -= amount` | Deposit reduces the balance | `deposit(50)` on Verified, check balance |
| M4 | `amount > balance` | `amount >= balance` | Cannot withdraw the full balance | `withdraw(100)` with balance 100 |
| M5 | `status.equals("Closed") || status.equals("Suspended")` | `status.equals("Closed")` | Suspended accounts can withdraw | `withdraw(40)` on Suspended, balance 100 |
| M6 | `balance -= amount` | `balance += amount` | Withdrawal increases the balance | `withdraw(40)` on Verified, check balance |
| M7 | `status.equals("Closed") || status.equals("Suspended")` | `status.equals("Suspended")` | Closed accounts can withdraw | `withdraw(40)` on Closed, balance 100 |
| M8 | `status.equals("Closed") || amount <= 0` | `status.equals("Closed") && amount <= 0` | Wrong logical operator: invalid and Closed checks both lost | `deposit(-100)` on Verified; `deposit(50)` on Closed |
| M9 | `return true;` (end of withdraw) | `return false;` | Success reported as failure | `withdraw(40)` on Verified |