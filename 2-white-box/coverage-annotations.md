# White-box coverage annotations

[WhiteBoxTest.java](WhiteBoxTest.java) passed **60 of 60 JUnit cases** against the uploaded `BankingSystemCodePackage.java`. The target method covered **9/9 executable lines, 33/33 bytecode instructions and 12/12 branch outcomes**. The path and condition analysis below follows *Testing Lec2 – White-Box Testing*, slides 10–17 and 21–26.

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

P1, P2, P3, P6 and P4 reach all five returns and execute all four guards. The table gives one witness per decision outcome. Line numbers refer to the uploaded source.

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

## Measured package coverage

JaCoCo 0.8.13 counters below exclude test classes. The run used Eclipse ECJ 3.39.0 targeting Java 17 with debug information, JUnit Platform Console Standalone 1.11.0 and Java 21. Compiler differences can affect bytecode counters.

| Production class | Executable lines | Branch outcomes | Instructions | Methods |
|---|---:|---:|---:|---:|
| Account | 39/39 | 37/37 | 158/158 | 9/9 |
| AccountService | 14/14 | 8/8 | 59/59 | 5/5 |
| ClientController | 20/20 | 10/10 | 64/64 | 4/4 |
| TransactionProcessor | 9/10 | 12/12 | 33/36 | 1/2 |
| **Total** | **82/83** | **67/67** | **314/317** | **19/20** |

The uncovered line at 178 represents the implicit TransactionProcessor constructor. Its static validation method requires no instance.

| JUnit group | Cases | Main checks |
|---|---:|---|
| TransactionMetrics | 15 | Eight paths, six adjacent values and one check showing the method ignores balance |
| AccountOperations | 32 | Deposit, withdrawal, transfer guards, both balances, status switch and setter |
| ServiceAndController | 13 | Empty, first, later and missing lookups, success and failure messages, transfer limit |

Coverage describes the supplied implementation. For example, P4 and P8 document that it accepts a suspended account at 100, and the controller prints `$1000.0` in its error message. These observations do not establish compliance with the separate project requirements.

## Reproduce the run

Use the original upload because the repository's Maven Account class has a different API. From this directory, set SOURCE to the uploaded Java file and ECJ, JUNIT, AGENT and CLI to the absolute paths of the compiler, console, JaCoCo runtime agent and JaCoCo standalone CLI jars. The commands keep generated files in a temporary directory.

```bash
out=$(mktemp -d)
java -jar "$ECJ" -17 -g -proc:none -cp "$JUNIT" -d "$out" "$SOURCE" WhiteBoxTest.java
java "-javaagent:$AGENT=destfile=$out/test.exec,includes=banking.*" \
  -jar "$JUNIT" execute -cp "$out" -c banking.WhiteBoxTest --details=summary
java -jar "$CLI" report "$out/test.exec" --classfiles "$out" --csv "$out/report.csv" --xml "$out/report.xml"
cat "$out/report.csv"
```
