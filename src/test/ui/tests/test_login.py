"""Page 1: Login and role selection."""
import pytest
from selenium.webdriver.common.by import By
from selenium.webdriver.support import expected_conditions as EC

from helpers import URL, check, click, login_client, read_csv, submit_login, wait, wait_text


def test_L00_required_elements(driver):
    driver.get(URL + "login.html")
    for element_id in ["username", "password", "roleClient", "roleAdmin", "loginBtn", "notification"]:
        check("L00 " + element_id, True, driver.find_element(By.ID, element_id).is_displayed())


@pytest.mark.parametrize("row", read_csv("login_data.csv"), ids=lambda r: r["TestID"])
def test_login_rejected(driver, row):
    submit_login(driver, row["Username"], row["Password"], row["Role"])
    check(row["TestID"], row["Expected"], wait_text(driver, row["Field"]))
    check(row["TestID"] + " stays on login", URL + "login.html", driver.current_url)


@pytest.mark.parametrize("test_id, user, password, role, page", [
    ("L17", "ACC-1001", "1234", "Client", "dashboard.html"),
    ("L18", "admin", "admin123", "Administrator", "admin.html"),
])
def test_role_routing(driver, test_id, user, password, role, page):
    submit_login(driver, user, password, role)
    wait(driver, 10).until_not(EC.url_contains("login.html"))
    check(test_id, URL + page, driver.current_url)


def test_L19_logout(driver):
    login_client(driver, "ACC-1001")
    click(driver, "logoutBtn")
    wait(driver, 10).until(EC.url_contains("login.html"))
    check("L19", "Bank Login", driver.find_element(By.TAG_NAME, "h2").text)


@pytest.mark.parametrize("test_id, page", [("L20", "dashboard.html"), ("L21", "admin.html")])
def test_page_needs_login(driver, test_id, page):
    driver.get(URL + page)
    wait(driver, 10).until(EC.url_contains("login.html"))
    check(test_id, URL + "login.html", driver.current_url)
