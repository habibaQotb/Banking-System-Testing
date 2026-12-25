# White-box coverage annotations

[WhiteBoxTest.java](../src/test/java/banking/WhiteBoxTest.java) ran **74 cases with 65 passes and 9 failures** against the supplied banking classes. The full run includes all eight paths. The [defect log](known-defects.md) gives reproduction steps for all nine failures tagged `known-defect`.

| Cases | Requirement | Observed result |
|---|---|---|
| P4, P8 and the $99.99 Suspended case | Section 7 requires immediate rejection | All three returned true |
| Verified scores 299 and 851 | Sections 4 and 7 require an IllegalArgumentException with the specified message | Neither threw |
| Transfers of −$0.01, $0, $1,000.01 and $300.01 against a $300 balance in the last case | Section 4 requires the exact error containing `$1,000.00` | All four returned `$1000.0` and left both balances unchanged |

The tests apply the credit rules to the supplied `TransactionProcessor` as a validation target. They do not establish that real transactions invoke the separate TDD service. The path and condition analysis below follows *Testing Lec2 – White-Box Testing*, slides 10–17 and 21–26.

## Validation method

The [graph](control-flow-graph.png) labels each condition A–F. The rows below match the IDs in `followsValidationPath` and `rejectsSuspendedRegardlessOfAmount`. T and F mean evaluated true and false. A dash means evaluation stopped or Java skipped the operand. The traces come from following the source with each input. The JUnit assertions check the returned boolean.

| Case | A closed | B ≤ 0 | C suspended | D > 100 | E score < 600 | F > 500 | Observed return line |
|---|---|---|---|---|---|---|---|
| P1 | T | — | — | — | — | — | 10 false |
| P2 | F | T | — | — | — | — | 13 false |
| P3 | F | F | T | T | — | — | 16 false |
| P4 | F | F | T | F | F | — | 21 true |
| P5 | F | F | F | — | F | — | 21 true |
| P6 | F | F | F | — | T | T | 19 false |
| P7 | F | F | F | — | T | F | 21 true |
| P8 | F | F | T | F | T | F | 21 true |

### Statement and decision coverage

P1, P2, P3, P6 and P4 reach all five returns and execute all four guards. The table gives one witness per decision outcome. Line numbers refer to [TransactionProcessor.java](../src/main/java/banking/TransactionProcessor.java). The PNG uses the original combined file’s numbering. Subtract 172 to map its labels to this file.

| Line | Source decision | True | False |
|---|---|---|---|
| 9 | A | P1 | P2 |
| 12 | B | P2 | P3 |
| 15 | C && D | P3 | P4 |
| 18 | E && F | P6 | P7 |

All **8/8 source decision outcomes** and **12/12 atomic condition outcomes** occur. Every column A–F contains both T and F. [Path analysis](path-analysis.md) explains the **7/7 basis paths** and **8/8 feasible normal paths**.

### Multiple conditions and boundary values

Each pair has four possible input combinations. The table gives the mathematical truth values of the two operands, including the right operand when Java skips it. Only TT, TF and F– occur as runtime evaluation patterns.

| Expression | TT | TF | FT | FF |
|---|---|---|---|---|
| C && D | P3 | P4 | P5 | Verified, 0.01, score 601 |
| E && F | P6 | P7 | P5 | P4 |

The FF input for C and D comes from `checksAdjacentValues`. That test and P1–P8 exercise −0.01, 0 and 0.01 around zero, one cent below, at and above 100 and 500, and scores 599, 600 and 601. P5 and P6 isolate the credit threshold. P6 and P7 isolate the high-value threshold.

## Credit score service

The nine `CreditScoreChecks` cases exercise [CreditScoreService](../src/main/java/banking/CreditScoreService.java) through its public methods. Each test constructs a fresh service.

| Input | Decision exercised | Expected result |
|---|---|---|
| Closed with 299 or Suspended with 851, $500.01 | Status returns before score validation and short-circuits the message check | Reject without throwing or displaying a score denial |
| Verified with 299 or 851, $500 | Lower and upper violations of the range check | Throw with the exact section 7 message |
| Verified with 300, $0 | Inclusive lower bound and false outcome of the positive amount check | Reject with no score denial |
| Verified with 599, $500 | Amount skips the low-score condition | Approve |
| Verified with 599, $500.01 | Both high-value and low-score conditions hold | Reject with the exact section 7 denial |
| Verified with 600 or 850, $500.01 | High value with sufficient score, including the upper bound | Approve |

Section 7 gives the status guard priority. Rejecting zero in the service extends the transaction input rules to this method. Returning an empty string when the score did not cause a denial is an implementation convention.

## Measured coverage

JaCoCo 0.8.13 measured the complete WhiteBoxTest run, including the nine failing cases. The report covers the five production classes below and excludes mutants and test classes. Line and bytecode instruction counters show which code ran. Assertions independently check the results.

| Production class | Executable lines | Branch outcomes | Instructions | Methods |
|---|---:|---:|---:|---:|
| Account | 36/36 | 37/37 | 163/163 | 9/9 |
| AccountService | 15/15 | 8/8 | 59/59 | 5/5 |
| ClientController | 20/20 | 10/10 | 64/64 | 4/4 |
| TransactionProcessor | 10/10 | 12/12 | 36/36 | 2/2 |
| CreditScoreService | 15/15 | 18/18 | 67/67 | 6/6 |
| **Total** | **96/96** | **85/85** | **389/389** | **26/26** |

`defaultConstructorCompletesNormally` calls the implicit TransactionProcessor constructor on line 6. Static validation calls alone skip that line.

## Current suite

| JUnit group | Cases | Main checks |
|---|---:|---|
| CreditScoreChecks | 9 | Status priority, score range, amount guards and denial messages |
| TransactionMetrics | 18 | Constructor, eight paths, six adjacent values, two invalid scores and one check showing the method ignores balance |
| AccountOperations | 32 | Deposit, withdrawal, transfer guards, both balances, status switch and setter |
| ServiceAndController | 15 | Empty, first, later and missing lookups, success and failure messages, transfer limit |

### Assumptions and supplementary checks

- Section 4 sets the controller limit at $1,000. Smaller limits passed directly to Account isolate individual guards. The zero-balance metrics case records where balance validation occurs. Actual transfers must still reject insufficient funds.
- The withdrawal tests assume no overdraft and allow withdrawing the full balance. Cent increments are test inputs. The guidelines do not prescribe precision.
- Internal IDs, lookup order, missing accounts, direct setters, trigger aliases and exact messages other than the specified transfer error follow the supplied API. The status tests assume the relevant lifecycle prerequisites are satisfied.

## Review scope and open issue

The suite uses statement and branch testing and supplements them with boundary values, as described in the [ISTQB Foundation syllabus](https://istqb.org/wp-content/uploads/2024/11/ISTQB_CTFL_Syllabus_v4.0.1.pdf) (§§4.2.2 and 4.3). The amount examples use cent increments. The tests check both balances after transfers and create fresh accounts for each invocation. This review does not establish conformity with [ISO/IEC/IEEE 29119-4](https://www.iso.org/standard/79430.html).

A separate probe outside the original 60 cases found that both `Double.NaN` and `Double.POSITIVE_INFINITY` pass validation with balance 100, status Verified and score 600. Depositing either into a fresh verified account with balance 100 returns true and leaves the balance non-finite. The graph assumes finite amounts. Add rejection and unchanged-balance regression tests when correcting the production guards.

## Reproduce the run

Run `mvn -Dtest=WhiteBoxTest test` for all cases. Adding `-DexcludedGroups=known-defect` runs only the 65 passing cases and omits P4 and P8.

In VS Code, open [WhiteBoxTest.java](../src/test/java/banking/WhiteBoxTest.java) and click the test icon beside the class declaration to run all four JUnit groups.
