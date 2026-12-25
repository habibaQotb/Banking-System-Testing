# UI Testing (Section C)

Needs: Java 11+ (JDK), Python 3.10+, Google Chrome.

Run the tests (this compiles and starts the bank server by itself, on any free port):

    pip install -r requirements.txt
    cd tests
    pytest -v

Expected: `75 passed, 4 xfailed`. The 4 xfailed tests are the three known bugs in the supplied Java code.
Results are written to `results/report.csv`. Screenshots are saved for the bug tests only, in `results/screenshots/`.
One Chrome window is reused for all tests, and every test starts logged out with fresh data. The full run took about 60 seconds on Linux.
To run without browser windows, set the environment variable `HEADLESS=1` first.

Open the application by hand:

    cd app
    javac -encoding UTF-8 -d out BankingSystemCodePackage.java BankServer.java
    java -cp out banking.BankServer

Then go to http://localhost:8080/login.html

| Account | PIN | Role | Starting state |
|---|---|---|---|
| ACC-1001, ACC-1005, ACC-1006 | 1234 | Client | Verified |
| ACC-1002 | 1234 | Client | Suspended |
| ACC-1003 | 1234 | Client | Closed |
| ACC-1004 | 1234 | Client | Unverified |
| admin | admin123 | Administrator | |
