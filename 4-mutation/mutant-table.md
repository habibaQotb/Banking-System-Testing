### Task 2 – Mutants

Eleven mutants, one change each, made on the current `Account.java`. M1–M6 are the brief's suggested operators; M7–M11 are extras.
In each `AccountM*.java` file, the changed line is marked with a `MUTANT` comment.

| ID | Original statement | Mutated statement | Defect represented | Input that should detect it |
|---|---|---|---|---|
| M1 | `amount <= 0` (deposit) | `amount < 0` | Off-by-one: zero deposit accepted | `deposit(0)` on Verified |
| M2 | `status.equals("Closed") \|\| amount <= 0` | `amount <= 0` | Closed accounts accept deposits | `deposit(50)` on Closed |
| M3 | `balance += amount` | `balance -= amount` | Deposit reduces the balance | `deposit(50)` on Verified, check balance |
| M4 | `amount > balance` | `amount >= balance` | Cannot withdraw the full balance | `withdraw(100)` with balance 100 |
| M5 | `status.equals("Closed") \|\| status.equals("Suspended") \|\| amount <= 0` | `status.equals("Closed") \|\| amount <= 0` | Suspended accounts can withdraw | `withdraw(40)` on Suspended, balance 100 |
| M6 | `balance -= amount` | `balance += amount` | Withdrawal increases the balance | `withdraw(40)` on Verified, check balance |
| M7 | `status.equals("Closed") \|\| status.equals("Suspended") \|\| amount <= 0` | `status.equals("Suspended") \|\| amount <= 0` | Closed accounts can withdraw | `withdraw(40)` on Closed, balance 100 |
| M8 | `status.equals("Closed") \|\| amount <= 0` | `status.equals("Closed") && amount <= 0` | Wrong logical operator: invalid and Closed checks both lost | `deposit(-100)` on Verified; `deposit(50)` on Closed |
| M9 | `return true;` (end of withdraw) | `return false;` | Success reported as failure | `withdraw(40)` on Verified |
| M10 | `status.equals("Closed") \|\| status.equals("Suspended") \|\| amount <= 0` | `status.equals("Closed") \|\| status.equals("Suspended")` | Zero and negative withdrawals accepted | `withdraw(-50)` on Verified, check balance |
| M11 | `amount <= 0` (withdraw) | `amount < 0` | Off-by-one: zero withdrawal accepted | `withdraw(0)` on Verified |
