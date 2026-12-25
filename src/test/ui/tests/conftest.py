"""Pytest fixtures: one bank server and one browser, both reset before every test."""
import os
import shutil
import subprocess
import time
import urllib.request

import pytest
from selenium import webdriver

from helpers import PORT, RESULTS, TESTS, URL

APP = TESTS.parent / "app"


@pytest.fixture(scope="session", autouse=True)
def prepare():
    """Compile the Java code once and start with an empty results folder."""
    shutil.rmtree(RESULTS / "screenshots", ignore_errors=True)
    (RESULTS / "screenshots").mkdir(parents=True)
    (RESULTS / "report.csv").write_text("TestID,Expected,Actual,Status\n", encoding="utf-8")
    subprocess.run(["javac", "-encoding", "UTF-8", "-d", "out",
                    "BankingSystemCodePackage.java", "BankServer.java"], cwd=APP, check=True)


def call_server(path):
    """Send a request straight to our own server (never through a system proxy)."""
    opener = urllib.request.build_opener(urllib.request.ProxyHandler({}))
    with opener.open(URL + path, timeout=5) as response:
        return response.read()


@pytest.fixture(scope="session")
def server(prepare):
    """One bank server for the whole run. It is asked to stop itself at the end."""
    process = subprocess.Popen(["java", "-cp", "out", "banking.BankServer", str(PORT)], cwd=APP)
    try:
        for _ in range(300):
            if process.poll() is not None:
                pytest.exit("The bank server could not start. See the Java error above.", returncode=1)
            try:
                call_server("login.html")
                break
            except OSError:
                time.sleep(0.1)
        else:
            pytest.exit("The bank server did not answer within 30 seconds.", returncode=1)
        yield
        try:
            call_server("test/stop")
        except OSError:
            pass                                # it may close before it finishes answering
        process.wait(timeout=10)
    finally:
        if process.poll() is None:
            process.kill()


@pytest.fixture(scope="session")
def browser():
    """One Chrome window for the whole run, because opening Chrome is slow."""
    options = webdriver.ChromeOptions()
    # Stops Chrome's "change your password" pop-up from covering the page
    options.add_experimental_option("prefs", {"profile.password_manager_leak_detection": False})
    if os.environ.get("HEADLESS"):          # optional: run without a visible window
        options.add_argument("--headless=new")
        options.add_argument("--no-sandbox")
    chrome = webdriver.Chrome(options=options)
    try:
        chrome.set_window_size(1000, 850)
        yield chrome
    finally:
        chrome.quit()


@pytest.fixture
def driver(server, browser, request):
    """Gives each test the shared browser, logged out and with a single tab."""
    for extra_tab in browser.window_handles[1:]:
        browser.switch_to.window(extra_tab)
        browser.close()
    browser.switch_to.window(browser.window_handles[0])
    browser.get(URL + "login.html")
    browser.execute_script("sessionStorage.clear();")
    call_server("test/reset")               # every test starts with the same accounts
    yield browser
    if "BUG" in request.node.name:          # screenshots are only needed for the bug list
        browser.save_screenshot(str(RESULTS / "screenshots" / (request.node.name + ".png")))