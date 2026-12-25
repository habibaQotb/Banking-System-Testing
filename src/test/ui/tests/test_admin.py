"""Page 3: Admin approval and account management."""
import pytest
from selenium.webdriver.common.by import By

from helpers import (check, click, force_click, login_admin, login_client, read_csv, state, type_text, wait, wait_text)


def test_A00_required_elements(driver):
    login_admin(driver)
    headers = [h.text for h in driver.find_elements(By.CSS_SELECTOR, "#accountsTable th")]
    check("A00 headers", ["Account Number", "Owner Name", "Current Status", "Actions"], headers)
    rows = driver.find_elements(By.CSS_SELECTOR, "#accountRows tr")
    check("A00 rows", 6, len(rows))
    for row in rows:
        buttons = [b.text for b in row.find_elements(By.TAG_NAME, "button")]
        check("A00 buttons", ["Verify", "Suspend", "Close", "Appeal"], buttons)
    first = [cell.text for cell in rows[0].find_elements(By.TAG_NAME, "td")][:3]
    check("A00 first row", ["ACC-1001", "John Doe", "Verified"], first)
    check("A00 audit log", 1, len(driver.find_elements(By.ID, "auditLog")))


@pytest.mark.parametrize("row", read_csv("transition_data.csv"), ids=lambda r: r["TestID"])
def test_state_transition(driver, row):
    """All 4 states x 4 buttons. Illegal ones must be disabled AND refused by the backend."""
    button = row["Button"] + "-" + row["Account"]
    label = "status-" + row["Account"]
    login_admin(driver)
    check(row["TestID"] + " start", row["Status"], driver.find_element(By.ID, label).text)
    if row["Allowed"] == "yes":
        check(row["TestID"] + " button", "enabled", state(driver, button))
        click(driver, button)
        message = f"{row['Account']}: Status changed from {row['Status']} to {row['Expected']}"
    else:
        check(row["TestID"] + " button", "disabled", state(driver, button))
        force_click(driver, button)
        message = f"{row['Account']}: Action blocked: not allowed for a {row['Status']} account"
    check(row["TestID"] + " message", message, wait_text(driver, "notification"))
    check(row["TestID"] + " status", row["Expected"], driver.find_element(By.ID, label).text)
    check(row["TestID"] + " audit log", message, driver.find_element(By.ID, "auditLog").text)


def test_A17_suspend_locks_open_dashboard(driver):
    """The client's dashboard is open in one tab while the admin works in another."""
    login_client(driver, "ACC-1001")
    client_tab = driver.current_window_handle
    check("A17 before", "enabled", state(driver, "withdrawBtn"))

    driver.switch_to.new_window("tab")
    login_admin(driver)
    admin_tab = driver.current_window_handle
    click(driver, "Suspend-ACC-1001")
    wait_text(driver, "notification")
    check("A17 table label", "Suspended", driver.find_element(By.ID, "status-ACC-1001").text)

    driver.switch_to.window(client_tab)     # no page reload
    wait(driver, 5).until(lambda d: d.find_element(By.ID, "status").text == "Suspended")
    check("A17 withdraw", "disabled", state(driver, "withdrawBtn"))
    check("A17 transfer", "disabled", state(driver, "transferBtn"))

    driver.switch_to.window(admin_tab)      # an appeal unlocks the client again
    click(driver, "Appeal-ACC-1001")
    driver.switch_to.window(client_tab)
    wait(driver, 5).until(lambda d: d.find_element(By.ID, "status").text == "Verified")
    type_text(driver, "amount", "100")
    click(driver, "withdrawBtn")
    check("A17 after appeal", "Withdrawal successful", wait_text(driver, "notification"))
