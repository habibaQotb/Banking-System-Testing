### Task 3 – Kill the mutants

The full suite (`AccountTest`, 14 tests) was executed against the original and each mutant. All 14 tests pass on the original.

`MutationTest` runs this automatically: `mvn test "-Dtest=MutationTest"`. The saved output is in [evidence/mutation-run.txt](evidence/mutation-run.txt).

| Mutant | Test input | Original result | Mutant result | Outcome |
|---|---|---|---|---|
| M1 | `deposit(0)`, Verified, 100 | false, 100 | true, 100 | **Killed** (T02) |
| M2 | `deposit(50)`, Closed, 100 | false, 100 | true, 150 | **Killed** (T04) |
| M3 | `deposit(50)`, Verified, 100 | true, 150 | true, 50 | **Killed** (T01, T05, T06) |
| M4 | `withdraw(100)`, Verified, 100 | true, 0 | false, 100 | **Killed** (T09) |
| M5 | `withdraw(40)`, Suspended, 100 | false, 100 | true, 60 | **Killed** (T10) |
| M6 | `withdraw(40)`, Verified, 100 | true, 60 | true, 140 | **Killed** (T07, T09, T12) |
| M7 | `withdraw(40)`, Closed, 100 | false, 100 | true, 60 | **Killed** (T11) |
| M8 | `deposit(-100)`, Verified, 100 | false, 100 | true, 0 | **Killed** (T02, T03, T04) |
| M9 | `withdraw(40)`, Verified, 100 | true, 60 | false, 60 | **Killed** (T07, T09, T12) |
| M10 | `withdraw(-50)`, Verified, 100 | false, 100 | true, 150 | **Killed** (T13, T14) |
| M11 | `withdraw(0)`, Verified, 100 | false, 100 | true, 100 | **Killed** (T13) |
