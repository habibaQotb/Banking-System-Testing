# TDD Test Plan: Client Credit Score Check

## Objective
Add a check that approves or rejects a transaction based on the client's credit score, the amount and the account status, following section 7 of the project description.

## Scope
- In scope: `CreditScoreService.isTransactionApproved` and `CreditScoreService.getDenialMessage`.
- Out of scope: getting scores from a credit bureau, the UI, calling the check from `ClientController`, and the $1,000 transfer limit, which `ClientController` enforces.

## Approach
- JUnit 5 unit tests in `src/test/java/banking/CreditScoreServiceTest.java`.
- One parameterized test per rule. Each `@CsvSource` row is one test case.
- Equivalence partitioning and boundary value analysis.
- Red -> Green -> Refactor.

## Equivalence Classes
| Input | Class | Valid | Expected |
|---|---|---|---|
| Status | Verified | Yes | Continue to the other rules |
| Status | Closed, Suspended, Unverified* | Yes | `false` |
| Score | Below 300 | No | `IllegalArgumentException` |
| Score | 300-599 | Yes | Approved up to $500 only |
| Score | 600-850 | Yes | Approved for any positive amount |
| Score | Above 850 | No | `IllegalArgumentException` |
| Amount | 0 or less* | No | `false` |
| Amount | Above 0, up to $500 | Yes | Approved for any valid score |
| Amount | Above $500 | Yes | Approved only if the score is 600 or more |

The score and amount rows apply to Verified accounts. \* Our assumption, see [expected-behavior.md](expected-behavior.md).

## Boundary Values
- Score: 299, 300, 599, 600, 601, 850, 851
- Amount: -0.01, 0, 0.01, 499.99, 500, 500.01

## Test Cases
| ID | Rule | Method | Score | Amount ($) | Status | Expected | Actual (after Refactor) |
|---|---|---|---|---|---|---|---|
| TDD01 | 1 | isTransactionApproved | 700 | 100 | Closed | false | false |
| TDD02 | 1 | isTransactionApproved | 700 | 100 | Suspended | false | false |
| TDD03 | 1 | isTransactionApproved | 700 | 100 | Unverified | false | false |
| TDD04 | 1 | isTransactionApproved | 299 | 100 | Closed | false | false |
| TDD05 | 1 | isTransactionApproved | 851 | 100 | Suspended | false | false |
| TDD06 | 2 | isTransactionApproved | 299 | 100 | Verified | IllegalArgumentException + message | IllegalArgumentException + message |
| TDD07 | 2 | isTransactionApproved | 851 | 100 | Verified | IllegalArgumentException + message | IllegalArgumentException + message |
| TDD08 | 2 | isTransactionApproved | 299 | 500.01 | Verified | IllegalArgumentException + message | IllegalArgumentException + message |
| TDD09 | 2 | isTransactionApproved | 851 | 500.01 | Verified | IllegalArgumentException + message | IllegalArgumentException + message |
| TDD10 | 2 | isTransactionApproved | 0 | 100 | Verified | IllegalArgumentException + message | IllegalArgumentException + message |
| TDD11 | 2 | isTransactionApproved | -100 | 100 | Verified | IllegalArgumentException + message | IllegalArgumentException + message |
| TDD12 | 3 | isTransactionApproved | 300 | 0.01 | Verified | true | true |
| TDD13 | 3 | isTransactionApproved | 300 | 499.99 | Verified | true | true |
| TDD14 | 3 | isTransactionApproved | 300 | 500 | Verified | true | true |
| TDD15 | 3 | isTransactionApproved | 599 | 500 | Verified | true | true |
| TDD16 | 3 | isTransactionApproved | 850 | 500 | Verified | true | true |
| TDD17 | 3 | isTransactionApproved | 300 | 500.01 | Verified | false | false |
| TDD18 | 3 | isTransactionApproved | 599 | 500.01 | Verified | false | false |
| TDD19 | 3 | isTransactionApproved | 600 | 500.01 | Verified | true | true |
| TDD20 | 3 | isTransactionApproved | 601 | 500.01 | Verified | true | true |
| TDD21 | 3 | isTransactionApproved | 850 | 500.01 | Verified | true | true |
| TDD22 | 3 | isTransactionApproved | 599 | 1000 | Verified | false | false |
| TDD23 | 3 | isTransactionApproved | 600 | 1000 | Verified | true | true |
| TDD24 | 4 | isTransactionApproved | 700 | 0 | Verified | false | false |
| TDD25 | 4 | isTransactionApproved | 700 | -0.01 | Verified | false | false |
| TDD26 | 4 | isTransactionApproved | 700 | -100 | Verified | false | false |
| TDD27 | Message | getDenialMessage | 300 | 500.01 | Verified | denial message | denial message |
| TDD28 | Message | getDenialMessage | 599 | 500.01 | Verified | denial message | denial message |
| TDD29 | Message | getDenialMessage | 600 | 500.01 | Verified | empty text | empty text |
| TDD30 | Message | getDenialMessage | 599 | 500 | Verified | empty text | empty text |
| TDD31 | Message | getDenialMessage | 599 | 0 | Verified | empty text | empty text |
| TDD32 | Message | getDenialMessage | 599 | 500.01 | Closed | empty text | empty text |

The exception and denial tests compare the full message text.

## Entry / Exit Criteria
- Entry: the stub and the tests compile, and all 32 cases fail (Red).
- Exit: all 32 cases pass (Green) and still pass after the refactor.