# TDD Summary: Client Credit Score Check

## 1. Red phase
- Wrote the 18 tests (TDD01-TDD18) first, plus a stub `CreditScoreService` whose methods throw `UnsupportedOperationException`.
- Command: `mvn test -Dtest=CreditScoreServiceTest`
- Result Summary: Tests run: 18, Failures: 5, Errors: 13, Skipped: 0
- Evidence: [red-run.txt](evidence/red-run.txt), screenshot: [red-screenshot.png](evidence/red-screenshot.png)

## 2. Green phase
- Wrote the simplest implementation that satisfies the tests.
- Result: Tests run: 18, Failures: 0, Errors: 0, Skipped: 0
- Evidence: [green-run.txt](evidence/green-run.txt), screenshot: [green-screenshot.png](evidence/green-screenshot.png)

## 3. Refactor phase
- Replaced magic numbers with named constants, moved range checking into one `validate` method, reused `checkEligibility` in the other two methods.
- Re-ran the tests: Tests run: 18, Failures: 0, Errors: 0, Skipped: 0
- Evidence: [refactor-run.txt](evidence/refactor-run.txt), screenshot: [refactor-screenshot.png](evidence/refactor-screenshot.png)

## 4. Thought process
- We started from the requirement, not the code. Before writing any test, we listed the score ranges and picked the boundary values (299, 300, 499, 500, 649, 650, 850, 851).
- Writing the tests first felt backwards at the start, since we couldn't try anything out. It did force us to decide exactly what each method should return.
- Our first run was red on purpose. Seeing all 18 tests fail against the stub told us the tests were really checking something and weren't passing by accident.
- The run split into 13 errors and 5 failures. The 5 failures were the invalid-score tests, which expected `IllegalArgumentException` but got the stub's exception, so those tests were doing their job.
- For Green we wrote the simplest code we could, even though it repeated the same range check three times. We saved the cleanup for the refactor step.
- During the refactor we moved the checks into one method and replaced the magic numbers with constants. We reran all 18 tests after each change to be sure nothing broke.


## 5. Key learning points
- Writing the tests first showed that the spec never said what happens with an invalid score, so we added the `IllegalArgumentException` rule.
- A test that fails for the right reason is useful. A test that fails because of a typo isn't.
- Keeping Green simple and refactoring afterwards was easier than trying to write clean code on the first attempt.
- The tests made the refactor safe. We could change the structure and know right away if the behavior changed.
- Boundary tests are cheap and catch the most likely mistakes, such as `>` instead of `>=`.

## 6. Coverage -> later :)
- JaCoCo/VS Code coverage for `CreditScoreService`: TO BE FILLED