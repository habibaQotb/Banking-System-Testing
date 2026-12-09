"""Shared Selenium fixtures for the Client Dashboard UI tests."""
import pathlib
import pytest
from selenium import webdriver
from selenium.webdriver.common.by import By
from selenium.webdriver.support.ui import WebDriverWait
from selenium.webdriver.support import expected_conditions as EC

APP = pathlib.Path(__file__).resolve().parent.parent / "app" / "dashboard.html"


@pytest.fixture
def driver():
    opts = webdriver.ChromeOptions()
    opts.add_argument("--headless=new")      # remove this line to watch the browser
    opts.add_argument("--window-size=1000,900")
    d = webdriver.Chrome(options=opts)       # Selenium Manager finds chromedriver
    yield d
    d.quit()                                 # always runs, even when a test fails


class DashboardPage:
    """Page Object: keeps locators in one place so tests read like test cases."""
    def __init__(self, driver):
        self.d = driver
        self.wait = WebDriverWait(driver, 5)

    def open(self, status="Verified", balance=1000, account="123456789"):
        self.d.get(f"{APP.as_uri()}?status={status}&balance={balance}&account={account}")
        self.wait.until(EC.text_to_be_present_in_element((By.ID, "status"), status))
        return self

    def el(self, id_):          return self.d.find_element(By.ID, id_)
    def text(self, id_):        return self.el(id_).text.strip()
    def enabled(self, id_):     return self.el(id_).is_enabled()

    def type_amount(self, value):
        box = self.el("amount"); box.clear(); box.send_keys(value)

    def type_target(self, value):
        box = self.el("targetAccount"); box.clear(); box.send_keys(value)

    def click(self, btn_id):
        self.el(btn_id).click()
        self.wait.until(lambda d: d.find_element(By.ID, "notification").text.strip() != "")

    def notification(self):
        n = self.el("notification")
        return n.text.strip(), n.get_attribute("class")


@pytest.fixture
def page(driver):
    return DashboardPage(driver)


@pytest.fixture(autouse=True)
def screenshot_on_failure(request, driver):
    """Evidence for the UI bug list: save a screenshot whenever a test fails."""
    yield
    rep = getattr(request.node, "rep_call", None)
    if rep is not None and rep.failed:
        out = pathlib.Path("screenshots"); out.mkdir(exist_ok=True)
        driver.save_screenshot(str(out / f"{request.node.name}.png"))


@pytest.hookimpl(hookwrapper=True)
def pytest_runtest_makereport(item, call):
    outcome = yield
    rep = outcome.get_result()
    setattr(item, "rep_" + rep.when, rep)
