# White-box defect log

The supplied application remains unchanged. The full [white-box suite](../src/test/java/banking/WhiteBoxTest.java) reported **74 cases, 65 passes, 9 failures, 0 errors and 0 skipped**. The nine failures demonstrate three open defects. All nine credit service cases and the TransactionProcessor constructor check passed.

Run the following commands separately from the repository root.

| Command | Scope |
|---|---|
| `mvn -Dtest=WhiteBoxTest test` | Full evidence run. Maven reports a failed build while these defects remain. |
| `mvn -Dtest=WhiteBoxTest -Dgroups=known-defect test` | Only the nine failing cases |
| `mvn -Dtest=WhiteBoxTest -DexcludedGroups=known-defect test` | Remaining 65 cases. This omits paths P4 and P8. |

The JUnit tag groups the cases without disabling them. Use the full run for [coverage evidence](coverage-annotations.md).

## WB-01 · Suspended requests approved at or below $100

[rejectsSuspendedRegardlessOfAmount](../src/test/java/banking/WhiteBoxTest.java#L70) reproduces three failures. These correspond to black-box defect BB-04.

Call `validateTransactionMetrics` with Suspended status, a $1,000 balance and each amount and score below.

| Case | Amount | Score | Section 7 requires | Actual |
|---|---:|---:|---|---|
| P4 | $100.00 | 600 | false | true |
| P8 | $100.00 | 599 | false | true |
| Below $100 | $99.99 | 599 | false | true |

[TransactionProcessor](../src/main/java/banking/TransactionProcessor.java#L15) checks suspension only when the amount exceeds $100. Both [paths](path-analysis.md) reach the approval return. Section 7 requires immediate rejection regardless of score.

## WB-02 · Out-of-range scores accepted

[rejectsOutOfRangeScores](../src/test/java/banking/WhiteBoxTest.java#L82) reproduces two failures corresponding to BB-05.

Call `validateTransactionMetrics` with Verified status, a $1,000 balance, a $100 amount and scores 299 and 851 in separate calls. Sections 4 and 7 require both calls to throw `IllegalArgumentException` with the message `Invalid credit score. Score must be between 300 and 850.`

Both calls returned `true`. [TransactionProcessor](../src/main/java/banking/TransactionProcessor.java#L18) checks the high-value threshold without validating the inclusive 300–850 range. The separate CreditScoreService correctly rejects these scores.

## WB-03 · Transfer failure message formats the limit incorrectly

[controllerReportsRejectedTransfer](../src/test/java/banking/WhiteBoxTest.java#L319) reproduces four failures corresponding to BB-06.

Use a fresh Verified sender and a Verified recipient holding $25 for each call to `handleTransfer`. With $1,500 available, try −$0.01, $0 and $1,000.01 separately. With $300 available, try $300.01.

| Result | Message |
|---|---|
| Required by section 4 | `Transfer failed: Check status, balance, or transfer limit ($1,000.00)` |
| Observed in all four cases | `Transfer failed: Check status, balance, or transfer limit ($1000.0)` |

[ClientController](../src/main/java/banking/ClientController.java#L44) inserts the raw double into the message. All four transfers were rejected and both balances remained unchanged. Only the message assertion failed.
