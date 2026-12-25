# Black-Box Test Cases

Expected results come from the project guidelines (sections 2, 3, 4 and 7), not from the source code.

**Summary:** 81 test cases, 68 passed, 13 failed.

- DEP, WD, TR and CS cases are automated in `src/test/java/banking/BlackBoxTest.java` (55 tests).
- LG and AF cases ran the page's own JavaScript in Node (with a stand-in for the page elements) against `BankServer`. This is not a browser run; the browser tests are in `3-ui`.

Run the 55 Java cases: `mvn test -Dtest=BlackBoxTest` (the 13 failures are expected, see Defects).
Run without known defects: `mvn test -Dtest=BlackBoxTest -DexcludedGroups=known-defect`

## Login page
| ID | Technique | Client ID | Password | Role | Expected | Actual | Result |
|---|---|---|---|---|---|---|---|
| LG01 | EP valid | ACC-1001 | 1234 | Client | Client Dashboard opens | Client Dashboard opens | Pass |
| LG02 | EP valid | admin | admin123 | Administrator | Admin Dashboard opens | Admin Dashboard opens | Pass |
| LG03 | EP invalid: blank | "" | 1234 | Client | Client ID cannot be blank. | Client ID cannot be blank. | Pass |
| LG04 | EP invalid: spaces only | "   " | 1234 | Client | Client ID cannot be blank. | Client ID cannot be blank. | Pass |
| LG05 | BVA: 3 digits (7 chars) | ACC-100 | 1234 | Client | Invalid format. Expected format: ACC-XXXX. | Invalid format. Expected format: ACC-XXXX. | Pass |
| LG06 | BVA: 5 digits (9 chars) | ACC-10011 | 1234 | Client | Invalid format. Expected format: ACC-XXXX. | Invalid format. Expected format: ACC-XXXX. | Pass |
| LG07 | EP invalid: lower-case prefix | acc-1001 | 1234 | Client | Invalid format. Expected format: ACC-XXXX. | Invalid format. Expected format: ACC-XXXX. | Pass |
| LG08 | EP invalid: wrong prefix | ABC-1001 | 1234 | Client | Invalid format. Expected format: ACC-XXXX. | Invalid format. Expected format: ACC-XXXX. | Pass |
| LG09 | EP invalid: no hyphen | ACC1001 | 1234 | Client | Invalid format. Expected format: ACC-XXXX. | Invalid format. Expected format: ACC-XXXX. | Pass |
| LG10 | EP invalid: letter in digits | ACC-10A1 | 1234 | Client | Invalid format. Expected format: ACC-XXXX. | Invalid format. Expected format: ACC-XXXX. | Pass |
| LG11 | EP valid format, unknown account | ACC-0000 | 1234 | Client | No field error (login then fails: wrong details) | No field error (login then fails: wrong details) | Pass |
| LG12 | BVA: password 3 | ACC-1001 | abc | Client | Password must be at least 4 characters long. | Password must be at least 4 characters long. | Pass |
| LG13 | BVA: password 4 | ACC-1001 | abc1 | Client | No field error (login then fails: wrong details) | No field error (login then fails: wrong details) | Pass |
| LG14 | BVA: password 5 | ACC-1001 | abc12 | Client | No field error (login then fails: wrong details) | No field error (login then fails: wrong details) | Pass |
| LG15 | BVA: password 7 | ACC-1001 | abc1234 | Client | No field error (login then fails: wrong details) | No field error (login then fails: wrong details) | Pass |
| LG16 | BVA: password 8 | ACC-1001 | abcd1234 | Client | No field error (login then fails: wrong details) | No field error (login then fails: wrong details) | Pass |
| LG17 | BVA: password 9 | ACC-1001 | abcd12345 | Client | Password cannot exceed 8 characters. | Password cannot exceed 8 characters. | Pass |
| LG18 | EP invalid: special character | ACC-1001 | ab@12 | Client | Password must contain alphanumeric characters only. | Password must contain alphanumeric characters only. | Pass |
| LG19 | EP invalid: space in password | ACC-1001 | ab 12 | Client | Password must contain alphanumeric characters only. | Password must contain alphanumeric characters only. | Pass |
| LG20 | EP invalid: no role | ACC-1001 | 1234 | none | Please select a user role. | Please select a user role. | Pass |

## Amount input field (dashboard)
| ID | Technique | Input | Expected | Actual | Result |
|---|---|---|---|---|---|
| AF01 | EP invalid: empty | "" | Inline error | Amount must be a number, for example 50 or 50.25. | Pass |
| AF02 | EP invalid: letters | "abc" | Inline error | Amount must be a number, for example 50 or 50.25. | Pass |
| AF03 | EP invalid: negative | "-5" | Inline error | Amount must be greater than zero. | Pass |
| AF04 | BVA: zero | "0" | Inline error | Amount must be greater than zero. | Pass |
| AF05 | BVA: smallest valid | "0.01" | Accepted | Accepted | Pass |
| AF06 | EP valid | "50" | Accepted | Accepted | Pass |

## Deposit (balance 500)
| ID | Technique | Input | Expected | Actual | Result |
|---|---|---|---|---|---|
| DEP01 | EP invalid | Verified, -50 | Refused, balance unchanged | As expected | Pass |
| DEP02 | BVA | Verified, -0.01 | Refused, balance unchanged | As expected | Pass |
| DEP03 | BVA | Verified, 0 | Refused, balance unchanged | As expected | Pass |
| DEP04 | BVA | Verified, 0.01 | Accepted, balance updated | As expected | Pass |
| DEP05 | EP valid | Verified, 250 | Accepted, balance updated | As expected | Pass |
| DEP06 | EP status | Suspended, 50 | Accepted, balance updated | As expected | Pass |
| DEP07 | EP status | Closed, 50 | Refused, balance unchanged | As expected | Pass |
| DEP08 | EP status | Unverified, 50 | Refused, balance unchanged | Deposit successful | FAIL |
| DEP09 | EP invalid: not a number | Verified, NaN | Refused, balance unchanged | Deposit successful | FAIL |
| DEP10 | EP invalid: infinite | Verified, Infinity | Refused, balance unchanged | Deposit successful | FAIL |

## Withdrawal (balance 500)
| ID | Technique | Input | Expected | Actual | Result |
|---|---|---|---|---|---|
| WD01 | BVA | Verified, -0.01 | Refused, balance unchanged | As expected | Pass |
| WD02 | BVA | Verified, 0 | Refused, balance unchanged | As expected | Pass |
| WD03 | BVA | Verified, 0.01 | Accepted, balance updated | As expected | Pass |
| WD04 | EP valid | Verified, 250 | Accepted, balance updated | As expected | Pass |
| WD05 | BVA | Verified, 499.99 | Accepted, balance updated | As expected | Pass |
| WD06 | BVA | Verified, 500 | Accepted, balance updated | As expected | Pass |
| WD07 | BVA | Verified, 500.01 | Refused, balance unchanged | As expected | Pass |
| WD08 | EP status | Suspended, 50 | Refused, balance unchanged | As expected | Pass |
| WD09 | EP status | Closed, 50 | Refused, balance unchanged | As expected | Pass |
| WD10 | EP status | Unverified, 50 | Refused, balance unchanged | Withdrawal successful | FAIL |

## Transfer
Unless the input says otherwise, the source is Verified with balance 5000 and the target is Verified.

| ID | Technique | Input | Expected | Actual | Result |
|---|---|---|---|---|---|
| TR01 | BVA | Verified, balance 5000, -0.01 | Refused, balance unchanged | As expected | Pass |
| TR02 | BVA | Verified, balance 5000, 0 | Refused, balance unchanged | As expected | Pass |
| TR03 | BVA | Verified, balance 5000, 0.01 | Accepted, balance updated | As expected | Pass |
| TR04 | EP valid | Verified, balance 5000, 500 | Accepted, balance updated | As expected | Pass |
| TR05 | BVA | Verified, balance 5000, 999.99 | Accepted, balance updated | As expected | Pass |
| TR06 | BVA | Verified, balance 5000, 1000 | Accepted, balance updated | As expected | Pass |
| TR07 | BVA | Verified, balance 5000, 1000.01 | Refused, balance unchanged | As expected | Pass |
| TR08 | BVA | Verified, balance 300, 299.99 | Accepted, balance updated | As expected | Pass |
| TR09 | BVA | Verified, balance 300, 300 | Accepted, balance updated | As expected | Pass |
| TR10 | BVA | Verified, balance 300, 300.01 | Refused, balance unchanged | As expected | Pass |
| TR11 | EP source status | Suspended source, 100 | Refused, balance unchanged | As expected | Pass |
| TR12 | EP source status | Closed source, 100 | Refused, balance unchanged | As expected | Pass |
| TR13 | EP target status | Suspended target, 100 | Accepted, balance updated | As expected | Pass |
| TR14 | EP target status | Closed target, 100 | Refused, balance unchanged | As expected | Pass |
| TR15 | EP invalid target | Target ACC-9999, 100 | Refused, balance unchanged | As expected | Pass |
| TR16 | EP source status | Unverified source, 100 | Refused, balance unchanged | Transfer successful | FAIL |
| TR17 | EP target status | Unverified target, 100 | Refused, balance unchanged | Transfer successful | FAIL |
| TR18 | BVA daily total 1000 | 500 then 500 | Both accepted | As expected | Pass |
| TR19 | BVA daily total 1000.01 | 500 then 500.01 | Second refused | Both accepted | FAIL |
| TR20 | EP over daily total | 600 then 600 | Second refused | Both accepted | FAIL |
| TR21 | Error message | 1500 | ... transfer limit ($1,000.00) | ... transfer limit ($1000.0) | FAIL |

## Credit score check
Input is status, score, amount. Tested through `TransactionProcessor.validateTransactionMetrics`.

| ID | Technique | Input | Expected | Actual | Result |
|---|---|---|---|---|---|
| CS01 | BVA score 300 | Verified, 300, 500 | Approved (true) | As expected | Pass |
| CS02 | BVA amount | Verified, 599, 499.99 | Approved (true) | As expected | Pass |
| CS03 | BVA amount | Verified, 599, 500 | Approved (true) | As expected | Pass |
| CS04 | BVA amount | Verified, 599, 500.01 | Rejected (false) | As expected | Pass |
| CS05 | BVA score 600 | Verified, 600, 500.01 | Approved (true) | As expected | Pass |
| CS06 | BVA score 601 | Verified, 601, 800 | Approved (true) | As expected | Pass |
| CS07 | EP low score, high value | Verified, 300, 800 | Rejected (false) | As expected | Pass |
| CS08 | BVA score 850 | Verified, 850, 800 | Approved (true) | As expected | Pass |
| CS09 | EP status | Closed, 700, 50 | Rejected (false) | As expected | Pass |
| CS10 | EP status | Suspended, 700, 100.01 | Rejected (false) | As expected | Pass |
| CS11 | EP status | Suspended, 700, 50 | Rejected (false) | Approved (true) | FAIL |
| CS12 | BVA amount | Suspended, 700, 100 | Rejected (false) | Approved (true) | FAIL |
| CS13 | BVA score 299 | Verified, 299, 100 | IllegalArgumentException | Approved, no exception | FAIL |
| CS14 | BVA score 851 | Verified, 851, 100 | IllegalArgumentException | Approved, no exception | FAIL |

## Defects found
| Defect | Cases | Description | Severity |
|---|---|---|---|
| BB-01 | DEP08, WD10, TR16, TR17 | Unverified accounts can deposit, withdraw, send and receive money | High |
| BB-02 | TR19, TR20 | The daily transfer limit is not enforced, only the per-transaction limit | High |
| BB-03 | DEP09, DEP10 | NaN and Infinity are accepted as deposit amounts | High |
| BB-04 | CS11, CS12 | A Suspended account is approved for amounts up to 100 by the credit check | Medium |
| BB-05 | CS13, CS14 | A credit score outside 300-850 does not throw IllegalArgumentException | Medium |
| BB-06 | TR21 | The limit is shown as $1000.0 instead of $1,000.00 | Low |

## Specification gaps and assumptions
- Unverified transfers: the guidelines only mention deposits and withdrawals. We assume transfers are blocked too, because all features are unlocked only for Verified.
- Suspended deposits: the guidelines call Suspended "view-only" but lock only withdrawals and transfers. We assume deposits are allowed.
- Administrator username: the ACC-XXXX rule is for Client IDs, so `admin` is accepted for the Administrator role.
- Blank password: no message is defined for it.
- Credit check: the deposit, withdrawal and transfer methods take no credit score, so the rule can only be tested on `TransactionProcessor`. It is not applied to real transactions.
- The separate [TDD service](../7-tdd/expected-behavior.md) requires a score of at least 600 for amounts above $500. These black-box credit cases target `TransactionProcessor`.
