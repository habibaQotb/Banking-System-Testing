# Transaction validation paths

The eight cases in [WhiteBoxTest.java](../src/test/java/banking/WhiteBoxTest.java) exercise every feasible normal path through `TransactionProcessor.validateTransactionMetrics` in [TransactionProcessor.java](../src/main/java/banking/TransactionProcessor.java) (lines 7–22). The diagram labels refer to the original combined source file. Subtract 172 from each label for the current line number. The first seven form an independent basis. P8 checks an additional combination of two previously tested branches.

![Control flow through predicates A to F and five returns](control-flow-graph.png)

## Graph and cyclomatic complexity

Following *Testing Lec2 – White-Box Testing*, slides 18–26, count each predicate that can redirect execution. Java evaluates the right operand of `&&` only when the left operand is true. The four source decisions therefore contain six predicate nodes.

| Node | Predicate | True successor | False successor |
|---|---|---|---|
| A | Status equals Closed | R1 | B |
| B | Amount ≤ 0 | R2 | C |
| C | Status equals Suspended | D | E |
| D | Amount > 100 | R3 | E |
| E | Credit score < 600 | F | OK |
| F | Amount > 500 | R4 | OK |

A is the entry. R1–R4 each return false, OK returns true, and every return leads to EXIT. The diagram shares the final segment of the four rejection edges for readability.

- **Nodes** add up to 12 from six predicates, five returns and one exit.
- **Edges** add up to 17 from twelve predicate outcomes and five return edges.
- **McCabe complexity** is `V(G) = E − N + 2 = 17 − 12 + 2 = 7`. The decision count gives the same result, `D + 1 = 6 + 1 = 7`.

A graph that treats each entire `if` as one node gives five independent paths. That model hides the two short-circuit branches.

## Test cases and independent edges

Expected results follow sections 2, 4 and 7. Routes show the supplied implementation. P4 and P8 reach OK and return true even though section 7 requires immediate rejection for Suspended accounts. Each invocation uses a balance of 1,000. The static method reads no shared state. The last column identifies one edge introduced by each basis path in order. Every route ends at EXIT.

| ID | Status | Amount | Score | Expected | Route | New edge |
|---|---|---:|---:|---|---|---|
| P1 | Closed | 0.01 | 600 | false | A → R1 | A → R1 |
| P2 | Verified | 0.00 | 600 | false | A → B → R2 | B → R2 |
| P3 | Suspended | 100.01 | 600 | false | A → B → C → D → R3 | D → R3 |
| P4 | Suspended | 100.00 | 600 | false | A → B → C → D → E → OK | D → E |
| P5 | Verified | 500.01 | 600 | true | A → B → C → E → OK | C → E |
| P6 | Verified | 500.01 | 599 | false | A → B → C → E → F → R4 | F → R4 |
| P7 | Verified | 500.00 | 599 | true | A → B → C → E → F → OK | F → OK |
| P8 | Suspended | 100.00 | 599 | false | A → B → C → D → E → F → OK | None |

## Why there are eight feasible paths

Three routes end early at R1, R2 or R3. A non-suspended account reaching E has three possible continuations, through E directly to OK or through F to either result. A suspended account reaching E has only two continuations. D has already established an amount at most 100, so F cannot find an amount above 500. This excludes the apparent ninth route through D to R4. The remaining count is **3 + 3 + 2 = 8**.

This analysis assumes non-null status and finite amounts. It covers the validation method only. The lookup loop in AccountService can iterate arbitrarily many times, so the suite makes no package-wide exhaustive path claim.

See [coverage annotations](coverage-annotations.md) for the condition matrix and measured results.
