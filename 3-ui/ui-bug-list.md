# UI Bug List

Found by the Selenium + Pytest suite in `src/test/ui`, run in Google Chrome.
Result: 79 tests, 75 passed, 4 expected failures (`xfail`). The 4 expected failures show the 3 bugs below.
All 3 bugs come from the supplied Java code. They are reported here, not fixed.

## BUG-01: Unverified account accepts deposits and withdrawals

- **Page:** Client Dashboard
- **Tests:** `test_BUG_01_unverified_account[depositBtn]`, `test_BUG_01_unverified_account[withdrawBtn]`
- **Steps:** Log in as ACC-1004 (Unverified, $100.00). Enter 50. Re-enable the disabled Deposit or Withdraw button and click it.
- **Expected:** The transaction is refused and the balance stays $100.00.
- **Actual:** "Deposit successful" with a balance of $150.00, or "Withdrawal successful" with a balance of $50.00.
- **Cause:** `Account.deposit()` and `Account.withdraw()` never check for the Unverified status. Only the page disables the buttons.
- **Severity:** High

[BUG-01 deposit](../src/test/ui/results/screenshots/test_BUG_01_unverified_account%5BdepositBtn%5D.png)
[BUG-01 withdrawal](../src/test/ui/results/screenshots/test_BUG_01_unverified_account%5BwithdrawBtn%5D.png)

## BUG-02: Transfer limit is shown in the wrong format

- **Page:** Client Dashboard
- **Test:** `test_BUG_02_limit_message`
- **Steps:** Log in as ACC-1005 (Verified, $5,000.00). Transfer 1500 to ACC-1001.
- **Expected:** `Transfer failed: Check status, balance, or transfer limit ($1,000.00)`
- **Actual:** `Transfer failed: Check status, balance, or transfer limit ($1000.0)`
- **Cause:** `ClientController.handleTransfer()` adds the number to the message without formatting it as money.
- **Severity:** Low

[BUG-02](../src/test/ui/results/screenshots/test_BUG_02_limit_message.png)

## BUG-03: Daily transfer limit is not enforced

- **Page:** Client Dashboard
- **Test:** `test_BUG_03_daily_limit`
- **Steps:** Log in as ACC-1005 (Verified, $5,000.00). Transfer 600 to ACC-1001, then transfer 600 again.
- **Expected:** The second transfer is refused, because the daily total would be $1,200. The balance stays $4,400.00.
- **Actual:** Both transfers succeed and the balance is $3,800.00.
- **Cause:** `Account.transfer()` compares each transfer with the $1,000 limit, but no daily total is kept.
- **Severity:** High

[BUG-03](../src/test/ui/results/screenshots/test_BUG_03_daily_limit.png)

## Other observations (no automated test)

- **Transfer from an Unverified account:** a request sent straight to the server succeeds. The cause is the same as BUG-01.
- **Transfer to the same account:** the message says "Transfer successful", but the balance does not change.
- **Amount `NaN`:** the dashboard rejects it, but a request sent straight to the server is accepted and the balance becomes `NaN`.
- **Wording:** the admin page says "not allowed for a Unverified acc