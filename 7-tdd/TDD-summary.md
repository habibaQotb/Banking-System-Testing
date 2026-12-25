# TDD Summary: Client Credit Score Check

## 1. Red phase
- Ran all 32 test cases (TDD01-TDD32) against a stub `CreditScoreService` whose two methods throw `UnsupportedOperationException`.
- Command: `mvn test -Dtest=CreditScoreServiceTest`
- Result: Tests run: 32, Failures: 6, Errors: 26, Skipped: 0
- Evidence: [red-run.txt](evidence/red-run.txt), screenshot: [red-screenshot.png](evidence/red-screenshot.png)

## 2. Green phase
- Replaced the stub with the simplest implementation that satisfies the tests: one plain `if` per rule.
- Result: Tests run: 32, Failures: 0, Errors: 0, Skipped: 0
- Evidence: [green-run.txt](evidence/green-run.txt), screenshot: [green-screenshot.png](evidence/green-screenshot.png)

## 3. Refactor phase
- Replaced the repeated numbers and texts with named constants, and moved the checks into three small methods: `isVerified`, `validateScore` and `isScoreTooLow`.
- Result: Tests run: 32, Failures: 0, Errors: 0, Skipped: 0
- Evidence: [refactor-run.txt](evidence/refactor-run.txt), screenshot: [refactor-screenshot.png](evidence/refactor-screenshot.png)

## 4. Thought process
Our first version followed the old project description, which only named the feature and gave no rules. We assumed three tiers (DENIED, LIMITED, FULL) that depended on the score alone. The new description gave exact rules that also use the amount and the account status, so we replaced the tests and the code and ran the whole Red -> Green -> Refactor process again.

We started from the rules in section 7 and turned each one into a test. The values sit on both sides of every limit: 299/300, 599/600 and 850/851 for the score, and 500/500.01 for the amount. We also tested a Closed account with an invalid score, because it shows that the status is checked before the score.

The Red run gave 6 failures and 26 errors. The 6 failures are the invalid-score cases: they expected `IllegalArgumentException` but got the stub's exception. The other 26 stopped at the stub's exception before reaching their assertion. All 32 failed because the feature was missing, not because of a mistake in the tests.

In Green we left the repeated numbers and conditions in place. We cleaned them up in the refactor, where the same 32 cases checked that the behavior had not changed.

We used one Red -> Green -> Refactor pass for the whole feature. The lecture recommends a small cycle for each rule, which would have shown how each test drives the next piece of code.

## 5. Key learning points
- Unclear requirements lead to wrong assumptions. All 18 of our old tests passed, but they were checking rules we had made up.
- Writing tests exposes gaps in the requirements. The new description does not cover Unverified accounts or amounts of 0 or less, so we recorded our decisions in [expected-behavior.md](expected-behavior.md).
- The order of the rules is part of the behavior, so it needs its own tests.
- Boundary tests are cheap and catch the most likely mistakes, such as `>` instead of `>=`.
- Parameterized tests cover many inputs without repeating the same test code.
- The tests made the refactor safe. We could change the structure and know right away if the behavior changed.

## 6. Coverage
- Coverage of `CreditScoreService`: 100%

![coverage](Coverage.png)