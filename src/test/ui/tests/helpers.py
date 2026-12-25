"""Small helper functions shared by the three test files."""
import csv
from pathlib import Path

from selenium.webdriver.common.by import By
from selenium.webdriver.support import expected_conditions as EC
from selenium.webdriver.support.ui import WebDriverWait

TESTS = Path(__file__).parent
RESULTS = TESTS.parent / "results"
import socket
with socket.socket() as s:                  # pick a free port, so an old server cannot get in the way
    s.bind(("127.0.0.1", 0))
    PORT = s.getsockname()[1]
URL = f"http://127.0.0.1:{PORT}/"


def read_csv(name):
    with open(TESTS / name, newline="", encoding="utf-8") as file:
        return list(csv.DictReader(file))


def check(test_id, expected, actual):
    """Write one line in results/report.csv, then assert."""
    status = "PASS" if actual == expected else "FAIL"
    with open(RESULTS / "report.csv", "a", newline="", encoding="utf-8") as file:
        csv.writer(file).writerow([test_id, expected, actual, status])
    assert actual == expected


def type_text(driver, element_id, value):
    box = driver.find_element(By.ID, element_id)
    box.clear()
    box.send_keys(value)


def click(driver, element_id):
    driver.find_element(By.ID, element_id).click()


def force_click(driver, element_id):
    """Remove the disabled attribute and click, like a user bypassing the UI."""
    driver.execute_script(
        "const b = document.getElementById(arguments[0]); b.disabled = false; b.click();", element_id)


def wait(driver, seconds):
    """Explicit wait that looks at the page every 0.1 s (Selenium's default is every 0.5 s)."""
    return WebDriverWait(driver, seconds, poll_frequency=0.1)


def wait_text(driver, element_id):
    """Wait until the element shows some text, then return it."""
    wait(driver, 10).until(lambda d: d.find_element(By.ID, element_id).text != "")
    return driver.find_element(By.ID, element_id).text


def submit_login(driver, username, password, role):
    driver.get(URL + "login.html")
    type_text(driver, "username", username)
    type_text(driver, "password", password)
    if role:
        click(driver, "roleClient" if role == "Client" else "roleAdmin")
    click(driver, "loginBtn")


def login_client(driver, account):
    submit_login(driver, account, "1234", "Client")
    wait(driver, 10).until(EC.url_contains("dashboard.html"))
    wait_text(driver, "status")


def login_admin(driver):
    submit_login(driver, "admin", "admin123", "Administrator")
    wait(driver, 10).until(EC.url_contains("admin.html"))
    wait_text(driver, "status-ACC-1001")


def state(driver, element_id):
    return "enabled" if driver.find_element(By.ID, element_id).is_enabled() else "disabled"
