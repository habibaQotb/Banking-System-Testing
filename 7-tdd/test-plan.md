# TDD Test Plan: Client Credit Score Check

## Objective
Add a credit score check that decides whether a client may transfer money and the transfer limit.
Tests are written before the implementation.

## Scope
- In scope: `CreditScoreService.checkEligibility`, `canTransfer`, `getTransferLimit`.
- Out of scope: fetching scores from a credit bureau, UI, `Account` changes.

## Approach
- Unit tests with JUnit 5 in `src/test/java/banking/tdd/CreditScoreServiceTest.java`.
- Equivalence partitioning (DENIED / LIMITED / FULL / invalid-low / invalid-high) and boundary value analysis.
- Red -> Green -> Refactor.

## Equivalence Classes
| Class | Range | Valid | Expected |
|---|---|---|---|
| Invalid low | <= 299 | No | IllegalArgumentException |
| DENIED | 300-499 | Yes | DENIED, cannot transfer, limit 0 |
| LIMITED | 500-649 | Yes | LIMITED, can transfer, limit 1000 |
| FULL | 650-850 | Yes | FULL, can transfer, limit 10000 |
| Invalid high | >= 851 | No | IllegalArgumentException |

## Boundary Values
299, 300, 499, 500, 649, 650, 850, 851

## Test Cases
| ID | Method | Input | Expected | Actual (after Green) |
|---|---|---|---|---|
| TDD01 | checkEligibility | 300 | DENIED | TO BE FILLED |
| TDD02 | checkEligibility | 499 | DENIED | TO BE FILLED |
| TDD03 | checkEligibility | 500 | LIMITED | TO BE FILLED |
| TDD04 | checkEligibility | 649 | LIMITED | TO BE FILLED |
| TDD05 | checkEligibility | 650 | FULL | TO BE FILLED |
| TDD06 | checkEligibility | 850 | FULL | TO BE FILLED |
| TDD07 | checkEligibility | 400 / 575 / 750 | DENIED / LIMITED / FULL | TO BE FILLED |
| TDD08 | checkEligibility | 299 | IllegalArgumentException | TO BE FILLED |
| TDD09 | checkEligibility | 851 | IllegalArgumentException | TO BE FILLED |
| TDD10 | checkEligibility | 0, -100 | IllegalArgumentException | TO BE FILLED |
| TDD11 | canTransfer | 499 | false | TO BE FILLED |
| TDD12 | canTransfer | 500 | true | TO BE FILLED |
| TDD13 | canTransfer | 650 | true | TO BE FILLED |
| TDD14 | canTransfer | 851 | IllegalArgumentException | TO BE FILLED |
| TDD15 | getTransferLimit | 499 | 0.0 | TO BE FILLED |
| TDD16 | getTransferLimit | 600 | 1000.0 | TO BE FILLED |
| TDD17 | getTransferLimit | 700 | 10000.0 | TO BE FILLED |
| TDD18 | getTransferLimit | 299 | IllegalArgumentException | TO BE FILLED |

## Entry / Exit Criteria
- Entry: stub compiles; tests compile and all 18 fail (Red).
- Exit: all 18 pass (Green); refactor done with tests still passing.