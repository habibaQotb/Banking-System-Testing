"""
Section C - UI Testing: Client Dashboard (Selenium 4 + Pytest)
Run:  pytest -v tests/
Groups:
  1. Rendering        - fields, labels and status label show correct values
  2. State/buttons    - buttons enabled/disabled according to account state
  3. Input validation - data-driven from ui_validation_data.csv
  4. Event sequences  - multi-step user flows (event-flow model)
  5. Robustness       - illegal actions blocked even if the UI is tampered with
"""
import csv
import pathlib
import pytest
from selenium.webdriver.common.by import By

BUTTONS = {"deposit": "btnDeposit", "withdraw": "btnWithdraw",
           "transfer": "btnTransfer", "statement": "btnStatement"}

# ---------------------------------------------------------------- 1. Rendering
def test_UI_R01_all_widgets_present(page):
    page.open()
    for id_ in ["clientName", "accountNumber", "balance", "status", "amount",
                "targetAccount", "btnDeposit", "btnWithdraw", "btnTransfer",
                "btnStatement", "notification"]:
        assert page.el(id_).is_displayed(), f"{id_} is missing or hidden"


def test_UI_R02_initial_values(page):
    page.open(balance=1000)
    assert page.text("clientName") == "John Doe"
    assert page.text("accountNumber") == "123456789"
    assert page.text("balance") == "$1,000.00"
    assert page.text("notification") == ""          # no stale message on load


def test_UI_R03_balance_is_read_only(page):
    """Balance must be displayed, never typed into ."""
    page.open()
    assert page.el("balance").tag_name != "input"


def test_UI_R04_button_labels(page):
    page.open()
    labels = [page.text(b) for b in BUTTONS.values()]
    assert labels == ["Deposit", "Withdraw", "Transfer", "View Statement"]


@pytest.mark.parametrize("status, css", [
    ("Verified", "st-Verified"), ("Suspended", "st-Suspended"),
    ("Closed", "st-Closed"), ("Unverified", "st-Unverified")])
def test_UI_R05_status_label_rendering(page, status, css):
    page.open(status=status)
    assert page.text("status") == status
    assert page.el("status").get_attribute("class") == css


# ------------------------------------------------------- 2. State-dependent UI
STATE_MATRIX = [
    # status,      deposit, withdraw, transfer, statement
    ("Verified",   True,  True,  True,  True),
    ("Suspended",  False, False, False, True),
    ("Closed",     False, False, False, True),
    ("Unverified", False, False, False, True),
]

@pytest.mark.parametrize("status, dep, wd, tr, st", STATE_MATRIX)
def test_UI_S01_buttons_enabled_by_state(page, status, dep, wd, tr, st):
    page.open(status=status)
    assert page.enabled("btnDeposit") == dep
    assert page.enabled("btnWithdraw") == wd
    assert page.enabled("btnTransfer") == tr
    assert page.enabled("btnStatement") == st


@pytest.mark.parametrize("status", ["Suspended", "Closed", "Unverified"])
def test_UI_S02_inputs_locked_when_not_verified(page, status):
    page.open(status=status)
    assert not page.enabled("amount")
    assert not page.enabled("targetAccount")


def test_UI_S03_transfer_disabled_when_suspended(page):
    """Explicit example from the project brief."""
    page.open(status="Suspended")
    assert not page.el("btnTransfer").is_enabled()


@pytest.mark.parametrize("status", ["Verified", "Suspended", "Closed"])
def test_UI_S04_statement_always_available(page, status):
    page.open(status=status)
    page.el("btnStatement").click()
    assert page.el("statement").is_displayed()


# --------------------------------------------- 3. Input validation (CSV data)
CSV_FILE = pathlib.Path(__file__).with_name("ui_validation_data.csv")
with open(CSV_FILE, newline="") as f:
    CASES = list(csv.DictReader(f))

@pytest.mark.parametrize("case", CASES, ids=[c["TestID"] for c in CASES])
def test_UI_V_input_validation(page, case):
    page.open(balance=case["Balance"])
    if case["Target"]:
        page.type_target(case["Target"])
    page.type_amount(case["Amount"])
    page.click(BUTTONS[case["Action"]])

    msg, kind = page.notification()
    assert msg == case["ExpectedMessage"]
    assert kind == case["ExpectedKind"]                # green vs red styling
    assert page.text("balance") == case["ExpectedBalance"]
    if kind == "error":
        # an inline field error must also be shown next to the bad field
        field_err = page.text("amountError") or page.text("targetError")
        assert field_err != ""


# ------------------------------------------------------ 4. Event sequences
def test_UI_E01_deposit_then_withdraw_updates_balance(page):
    page.open(balance=1000)
    page.type_amount("200"); page.click("btnDeposit")
    assert page.text("balance") == "$1,200.00"
    page.type_amount("700"); page.click("btnWithdraw")
    assert page.text("balance") == "$500.00"


def test_UI_E02_amount_field_cleared_after_success(page):
    page.open()
    page.type_amount("50"); page.click("btnDeposit")
    assert page.el("amount").get_attribute("value") == ""


def test_UI_E03_error_then_success_clears_error(page):
    page.open()
    page.type_amount("-5"); page.click("btnDeposit")
    assert page.text("amountError") != ""
    page.type_amount("5"); page.click("btnDeposit")
    assert page.text("amountError") == ""
    assert page.notification()[1] == "success"


def test_UI_E04_statement_lists_transactions(page):
    page.open(balance=1000)
    page.type_amount("100"); page.click("btnDeposit")
    page.type_amount("40");  page.click("btnWithdraw")
    page.el("btnStatement").click()
    items = [li.text for li in page.el("statement").find_elements(By.TAG_NAME, "li")]
    assert items == ["Deposit $100.00", "Withdrawal $40.00"]


def test_UI_E05_empty_statement_message(page):
    page.open()
    page.el("btnStatement").click()
    assert page.text("statement") == "No transactions yet."


# ------------------------------------------------------------ 5. Robustness
@pytest.mark.parametrize("status, button", [
    ("Closed", "btnDeposit"), ("Closed", "btnWithdraw"),
    ("Suspended", "btnWithdraw"), ("Suspended", "btnTransfer")])
def test_UI_X01_illegal_action_blocked_even_if_button_forced(page, driver, status, button):
    """Illegal transitions from the state table: a user who removes the
    'disabled' attribute in DevTools must still be refused."""
    page.open(status=status, balance=1000)
    driver.execute_script(
        "for (const id of ['amount','targetAccount',arguments[0]])"
        " document.getElementById(id).disabled = false;", button)
    page.type_target("987654321")
    page.type_amount("100")
    page.click(button)
    msg, kind = page.notification()
    assert msg == f"Action not allowed: account is {status}."
    assert kind == "error"
    assert page.text("balance") == "$1,000.00"          # balance untouched


def test_UI_X02_keyboard_only_deposit(page):
    """Accessibility: the flow works without a mouse (Tab + Enter)."""
    from selenium.webdriver.common.keys import Keys
    page.open(balance=1000)
    page.type_amount("10")
    page.el("btnDeposit").send_keys(Keys.ENTER)
    page.wait.until(lambda d: page.text("notification") != "")
    assert page.text("balance") == "$1,010.00"
