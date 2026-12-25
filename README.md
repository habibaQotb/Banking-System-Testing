# Banking System Testing

[Final testing report (PDF)](docs/final-report.pdf) · [Presentation (PowerPoint)](docs/final-presentation.pptx) · [Assumptions and scope](docs/assumptions.md)

## Required testing artifacts

| Artifact | Where to find it |
|---|---|
| Test case documents | The seven rows below link to inputs, expected outcomes and supporting evidence. |
| Code coverage report | [JaCoCo text export](docs/coverage-report.txt) and [class counters (CSV)](docs/white-box.csv) |
| UI bug list | [Three defects with reproduction notes and four screenshots](3-ui/ui-bug-list.md) |
| TDD summary | [Credit score decisions, lessons and red, green and refactor evidence](7-tdd/TDD-summary.md) |
| Final presentation | [Findings across all seven testing approaches](docs/final-presentation.pptx) |

## Test cases and evidence

| Approach | Inputs and expected results | Supporting evidence |
|---|---|---|
| Black box | [81 cases](1-black-box/test-cases.md) | [Boundaries](1-black-box/boundary-value-analysis.md) and [partitions](1-black-box/equivalence-partitioning.md) |
| White box | [Validation paths](2-white-box/path-analysis.md) | [Coverage](2-white-box/coverage-annotations.md) and [failures](2-white-box/known-defects.md) |
| Browser UI | [Login](src/test/ui/tests/login_data.csv), [buttons](src/test/ui/tests/button_state_data.csv), [amounts](src/test/ui/tests/amount_data.csv), [transactions](src/test/ui/tests/transaction_data.csv), [transitions](src/test/ui/tests/transition_data.csv) | [Checklist](3-ui/ui-test-checklist.md) and [recorded checks](src/test/ui/results/report.csv) |
| Mutation | [Account cases](4-mutation/test-case-table.md) | [Kill table](4-mutation/kill-table.md) and [score](4-mutation/mutation-score.md) |
| State transitions | [16 state cases](5-state/state-test-cases.md) | [Transition matrix](5-state/state-transition-matrix.md) and [source behavior](5-state/diagram-discrepancy-note.md) |
| Integration | [Withdrawal scenarios](6-integration/integration-test-plan.md) | [Driver and stub strategy](6-integration/mock-strategy.md) |
| Test-driven development | [32 credit score cases](7-tdd/test-plan.md) | [Decision table](7-tdd/expected-behavior.md) |

## Reproducing the Java results

Run `mvn test` from the repository root with Maven and JDK 17 or later. The December 26, 2026 run had **180 passes and 24 failures** across 204 tests, with no errors or skips. Maven reports a failed build. The failures include several checks of the same defect.

The Java total includes 55 black-box cases. The other 26 use JavaScript. The [Selenium suite](src/test/ui/README%20%281%29.md) runs separately. The saved coverage report includes failing white-box tests. Running Maven alone does not regenerate it.
