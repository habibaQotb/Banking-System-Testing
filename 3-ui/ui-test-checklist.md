# UI Test Checklist

Covers the login page, client dashboard and admin page in `src/test/ui/app/web`.
Tools: Python, Selenium, Pytest and CSV test data.
Result: 79 tests, 75 passed, 4 expected failures. 

## Automated Tests

A ticked box means the test was run and passed.

### Login page (`test_login.py`, 22 tests)

- [x] **L00:** All required fields, role options, the Login button and the notification box are shown.
- [x] **L01-L06, L16:** A blank or wrongly formatted Client ID is rejected with the exact error message.
- [x] **L07-L10:** A password that is too short, too long or has special characters is rejected.
- [x] **L11:** A role must be selected.
- [x] **L12-L15:** A wrong password, unknown account or wrong role cannot log in.
- [x] **L17-L18:** A client goes to the dashboard and an administrator goes to the admin page.
- [x] **L19:** Logout returns to the login page.
- [x] **L20-L21:** The dashboard and admin page cannot be opened without logging in.

### Client dashboard (`test_dashboard.py`, 39 tests)

- [x] **D01:** Name, account number, balance and all controls are shown.
- [x] **S01-S04:** The status label has the right text and color, and the right buttons are enabled for Verified, Suspended, Closed and Unverified.
- [x] **V01-V10:** Negative, zero, empty and non-numeric amounts show an error and are not submitted.
- [x] **V11-V12:** An empty or wrongly formatted target account is rejected.
- [x] **T01-T05:** Deposits and withdrawals, including 0.01, the full balance and 0.01 over the balance.
- [x] **T06-T08, T10-T11:** Transfers, including exactly $1,000, $1,000.01, more than the balance and an unknown account.
- [x] **T09:** A Suspended account can still deposit.
- [x] **T12-T13:** The target account receives the money, and View Statement lists the transaction.
- [x] **F01-F05:** Suspended and Closed accounts are still refused when a disabled button is forced.
- [ ] **BUG-01 (2 tests):** An Unverified account is refused when a disabled button is forced. Expected failure.
- [ ] **BUG-02:** The transfer limit is shown as $1,000.00. Expected failure.
- [ ] **BUG-03:** The $1,000 daily transfer limit is enforced. Expected failure.

### Admin page (`test_admin.py`, 18 tests)

- [x] **A00:** The account table, the four action buttons per row and the audit log are shown.
- [x] **A01-A16:** All 4 states with all 4 buttons. Valid changes work. Invalid ones are disabled and also refused by the server.
- [x] **A17:** Suspending a client locks their open dashboard without a reload, and an appeal unlocks it.

## Manual Checks


- [x]  Disabled buttons look disabled.
- [x]  Errors appear next to the field they belong to.
- [x]  The Tab key moves through the fields and buttons in visual order.
- [x]  Keyboard focus is visible on every control.
- [x]  The pages are usable at phone width (about 375 px).
- [x]  Success and error notifications are easy to tell apart.

