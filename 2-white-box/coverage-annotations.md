# White-box coverage annotations

[WhiteBoxTest.java](../src/test/java/banking/WhiteBoxTest.java) passed **60 of 60 JUnit cases** against [BankingSystemCodePackage.java](../src/main/java/banking/BankingSystemCodePackage.java). The target method covered **9/9 executable lines, 33/33 bytecode instructions and 12/12 branch outcomes**. The path and condition analysis below follows *Testing Lec2 – White-Box Testing*, slides 10–17 and 21–26.

## Validation method

The [graph](control-flow-graph.png) labels each condition A–F. The rows below match the IDs in `TransactionMetrics.followsValidationPath`. T and F mean evaluated true and false. A dash means evaluation stopped or Java skipped the operand. The traces come from following the source with each input. The JUnit assertions check the returned boolean.

| Case | A closed | B ≤ 0 | C suspended | D > 100 | E score < 600 | F > 500 | Return line |
|---|---|---|---|---|---|---|---|
| P1 | T | — | — | — | — | — | 182 false |
| P2 | F | T | — | — | — | — | 185 false |
| P3 | F | F | T | T | — | — | 188 false |
| P4 | F | F | T | F | F | — | 193 true |
| P5 | F | F | F | — | F | — | 193 true |
| P6 | F | F | F | — | T | T | 191 false |
| P7 | F | F | F | — | T | F | 193 true |
| P8 | F | F | T | F | T | F | 193 true |

### Statement and decision coverage

P1, P2, P3, P6 and P4 reach all five returns and execute all four guards. The table gives one witness per decision outcome. Line numbers refer to the linked source.

| Line | Source decision | True | False |
|---|---|---|---|
| 181 | A | P1 | P2 |
| 184 | B | P2 | P3 |
| 187 | C && D | P3 | P4 |
| 190 | E && F | P6 | P7 |

All **8/8 source decision outcomes** and **12/12 atomic condition outcomes** occur. Every column A–F contains both T and F. [Path analysis](path-analysis.md) explains the **7/7 basis paths** and **8/8 feasible normal paths**.

### Multiple conditions and boundary values

Each pair has four possible input combinations. The table gives the mathematical truth values of the two operands, including the right operand when Java skips it. Only TT, TF and F– occur as runtime evaluation patterns.

| Expression | TT | TF | FT | FF |
|---|---|---|---|---|
| C && D | P3 | P4 | P5 | Verified, 0.01, score 601 |
| E && F | P6 | P7 | P5 | P4 |

The FF input for C and D comes from `checksAdjacentValues`. That test and P1–P8 exercise −0.01, 0 and 0.01 around zero, one cent below, at and above 100 and 500, and scores 599, 600 and 601. P5 and P6 isolate the credit threshold. P6 and P7 isolate the high-value threshold.

## Measured coverage of the four classes in the source file

JaCoCo 0.8.13 counters below exclude test classes. The run used javac 25.0.4.1 targeting Java 17 with debug information, JUnit Platform Console Standalone 1.11.0 and Java 25. Compiler differences can affect bytecode counters.

| Production class | Executable lines | Branch outcomes | Instructions | Methods |
|---|---:|---:|---:|---:|
| Account | 36/36 | 37/37 | 163/163 | 9/9 |
| AccountService | 15/15 | 8/8 | 59/59 | 5/5 |
| ClientController | 20/20 | 10/10 | 64/64 | 4/4 |
| TransactionProcessor | 9/10 | 12/12 | 33/36 | 1/2 |
| **Total** | **80/81** | **67/67** | **319/322** | **19/20** |

The uncovered line at 178 represents the implicit TransactionProcessor constructor. Its static validation method requires no instance.

| JUnit group | Cases | Main checks |
|---|---:|---|
| TransactionMetrics | 15 | Eight paths, six adjacent values and one check showing the method ignores balance |
| AccountOperations | 32 | Deposit, withdrawal, transfer guards, both balances, status switch and setter |
| ServiceAndController | 13 | Empty, first, later and missing lookups, success and failure messages, transfer limit |

Coverage describes the supplied implementation. For example, P4 and P8 document that it accepts a suspended account at 100, and the controller prints `$1000.0` in its error message. These observations do not establish compliance with the separate project requirements.

## Review scope and open issue

The suite uses statement and branch testing and supplements them with boundary values, as described in the [ISTQB Foundation syllabus](https://istqb.org/wp-content/uploads/2024/11/ISTQB_CTFL_Syllabus_v4.0.1.pdf) (§§4.2.2 and 4.3). The amount examples use cent increments. The tests check both balances after transfers and create fresh accounts for each invocation. This review does not establish conformity with [ISO/IEC/IEEE 29119-4](https://www.iso.org/standard/79430.html).

A separate probe outside the 60 cases found that both `Double.NaN` and `Double.POSITIVE_INFINITY` pass validation with balance 100, status Verified and score 600. Depositing either into a fresh verified account with balance 100 returns true and leaves the balance non-finite. The graph assumes finite amounts. Add rejection and unchanged-balance regression tests when correcting the production guards.

## Reproduce the run

From the repository root, run `mvn -Dtest=WhiteBoxTest test` to execute all three nested groups. The test belongs to package `banking` so it can access the package-private production classes.

For JaCoCo coverage, run [the coverage script](../scripts/white-box-coverage.sh) with `./scripts/white-box-coverage.sh`. It requires a JDK supporting `--release 17`, Bash, curl, shasum and Maven Central access.
