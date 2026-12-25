"""Page 2: Client dashboard."""
import pytest
from selenium.webdriver.common.by import By
from selenium.webdriver.support.color import Color

from helpers import (check, click, force_click, login_client, read_csv, state, type_text, wait_text)


def test_D01_required_elements(driver):
    login_client(driver, "ACC-1001")
    check("D01 name", "John Doe", driver.find_element(By.ID, "clientName").text)
    check("D01 number", "ACC-1001", driver.find_element(By.ID, "accountNumber").text)
    check("D01 balance", "$1,000.00", driver.find_element(By.ID, "balance").text)
    for element_id in ["status", "amount", "target", "depositBtn", "withdrawBtn",
                       "transferBtn", "statementBtn", "notification"]:
        check("D01 " + element_id, True, driver.find_element(By.ID, element_id).is_displayed())


@pytest.mark.parametrize("row", read_csv("button_state_data.csv"), ids=lambda r: r["TestID"])
def test_status_label_and_buttons(driver, row):
    login_client(driver, row["Account"])
    label = driver.find_element(By.ID, "status")
    check(row["TestID"] + " status", row["Status"], label.text)
    check(row["TestID"] + " color", Color.from_string(row["Color"]).hex,
          Color.from_string(label.value_of_css_property("background-color")).hex)
    check(row["TestID"] + " deposit", row["Deposit"], state(driver, "depositBtn"))
    check(row["TestID"] + " withdraw", row["Withdraw"], state(driver, "withdrawBtn"))
    check(row["TestID"] + " transfer", row["Transfer"], state(driver, "transferBtn"))
    check(row["TestID"] + " statement", "enabled", state(driver, "statementBtn"))


@pytest.mark.parametrize("row", read_csv("amount_data.csv"), ids=lambda r: r["TestID"])
def test_invalid_amount(driver, row):
    login_client(driver, "ACC-1001")
    type_text(driver, "amount", row["Amount"])
    type_text(driver, "target", "ACC-1005")
    click(driver, row["Button"])
    check(row["TestID"], row["Expected"], wait_text(driver, "amountError"))
    check(row["TestID"] + " not submitted", "", driver.find_element(By.ID, "notification").text)
    check(row["TestID"] + " balance", "$1,000.00", driver.find_element(By.ID, "balance").text)


@pytest.mark.parametrize("test_id, target", [("V11", ""), ("V12", "1005")])
def test_invalid_target(driver, test_id, target):
    login_client(driver, "ACC-1001")
    type_text(driver, "amount", "50")
    type_text(driver, "target", target)
    click(driver, "transferBtn")
    check(test_id, "Invalid format. Expected format: ACC-XXXX.", wait_text(driver, "targetError"))
    check(test_id + " balance", "$1,000.00", driver.find_element(By.ID, "balance").text)


@pytest.mark.parametrize("row", read_csv("transaction_data.csv"), ids=lambda r: r["TestID"])
def test_transaction(driver, row):
    login_client(driver, row["Account"])
    type_text(driver, "amount", row["Amount"])
    type_text(driver, "target", row["Target"])
    click(driver, row["Button"])
    check(row["TestID"], row["Message"], wait_text(driver, "notification"))
    check(row["TestID"] + " balance", row["Balance"], driver.find_element(By.ID, "balance").text)


@pytest.mark.parametrize("test_id, account, amount, balance", [
    ("T10", "ACC-1005", "1000.01", "$5,000.00"),   # just over the $1,000 limit
    ("T11", "ACC-1006", "200.01", "$200.00"),      # just over the balance
])
def test_transfer_rejected(driver, test_id, account, amount, balance):
    login_client(driver, account)
    type_text(driver, "amount", amount)
    type_text(driver, "target", "ACC-1001")
    click(driver, "transferBtn")
    message = wait_text(driver, "notification")
    # The exact limit text has a known defect, tested separately in test_BUG_02
    check(test_id, "Transfer failed: Check status, balance, or transfer limit", message.split(" (")[0])
    check(test_id + " balance", balance, driver.find_element(By.ID, "balance").text)


def test_T12_transfer_reaches_target(driver):
    login_client(driver, "ACC-1001")
    type_text(driver, "amount", "300")
    type_text(driver, "target", "ACC-1005")
    click(driver, "transferBtn")
    wait_text(driver, "notification")
    login_client(driver, "ACC-1005")
    check("T12", "$5,300.00", driver.find_element(By.ID, "balance").text)


def test_T13_view_statement(driver):
    login_client(driver, "ACC-1001")
    type_text(driver, "amount", "50")
    click(driver, "depositBtn")
    wait_text(driver, "notification")
    click(driver, "statementBtn")
    check("T13", "ACC-1001: Deposit successful $50.00", wait_text(driver, "statement"))


@pytest.mark.parametrize("test_id, account, button, balance", [
    ("F01", "ACC-1002", "withdrawBtn", "$500.00"),
    ("F02", "ACC-1002", "transferBtn", "$500.00"),
    ("F03", "ACC-1003", "depositBtn", "$300.00"),
    ("F04", "ACC-1003", "withdrawBtn", "$300.00"),
    ("F05", "ACC-1003", "transferBtn", "$300.00"),
])
def test_forced_click_fails(driver, test_id, account, button, balance):
    """Automated invocation of a disabled button must still fail."""
    login_client(driver, account)
    type_text(driver, "amount", "50")
    type_text(driver, "target", "ACC-1001")
    force_click(driver, button)
    check(test_id, True, "failed" in wait_text(driver, "notification"))
    check(test_id + " balance", balance, driver.find_element(By.ID, "balance").text)


# ---- Known defects in the supplied Java code (see UI_Test_Report.docx) ----
# xfail = the test is correct but the application is wrong, so it is expected to fail.

@pytest.mark.xfail(strict=True, reason="BUG-01: Unverified account accepts deposits and withdrawals")
@pytest.mark.parametrize("button", ["depositBtn", "withdrawBtn"])
def test_BUG_01_unverified_account(driver, button):
    login_client(driver, "ACC-1004")
    type_text(driver, "amount", "50")
    force_click(driver, button)
    wait_text(driver, "notification")
    check("BUG-01 " + button, "$100.00", driver.find_element(By.ID, "balance").text)


@pytest.mark.xfail(strict=True, reason="BUG-02: limit shown as $1000.0 instead of $1,000.00")
def test_BUG_02_limit_message(driver):
    login_client(driver, "ACC-1005")
    type_text(driver, "amount", "1500")
    type_text(driver, "target", "ACC-1001")
    click(driver, "transferBtn")
    check("BUG-02", "Transfer failed: Check status, balance, or transfer limit ($1,000.00)",
          wait_text(driver, "notification"))


@pytest.mark.xfail(strict=True, reason="BUG-03: daily transfer limit is only checked per transaction")
def test_BUG_03_daily_limit(driver):
    login_client(driver, "ACC-1005")
    type_text(driver, "amount", "600")
    type_text(driver, "target", "ACC-1001")
    click(driver, "transferBtn")
    check("BUG-03 first transfer", "Transfer successful", wait_text(driver, "notification"))
    click(driver, "transferBtn")      # total for the day would be $1,200
    wait_text(driver, "notification")
    check("BUG-03 second transfer", "$4,400.00", driver.find_element(By.ID, "balance").text)
