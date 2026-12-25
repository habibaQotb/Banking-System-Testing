package banking;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/**
 * Black-box tests (equivalence partitioning and boundary value analysis).
 * Every expected value comes from the project guidelines, not from the source code.
 * Test IDs match 1-black-box/test-cases.md.
 * Tests tagged "known-defect" fail because the supplied code does not follow the guidelines.
 */
class BlackBoxTest {

    private static final double DELTA = 0.0001;

    private AccountService service;
    private ClientController controller;

    /** A fresh bank for each case: ACC-1001 is the source, ACC-1002 the target. */
    private void bank(String status, double balance, String targetStatus) {
        service = new AccountService();
        service.addAccount(new Account("ACC-1001", balance, status));
        service.addAccount(new Account("ACC-1002", 100, targetStatus));
        controller = new ClientController(service);
    }

    private double balanceOf(String number) {
        return service.findAccount(number).getBalance();
    }

    private void checkSingle(boolean ok, String result, double before, double change) {
        assertEquals(ok, result.endsWith("successful"), result);
        assertEquals(ok ? before + change : before, balanceOf("ACC-1001"), DELTA);
    }

    private void checkTransfer(boolean ok, String target, double amount, double balance) {
        String result = controller.handleTransfer("ACC-1001", target, amount);
        assertEquals(ok, result.equals("Transfer successful"), result);
        assertEquals(ok ? balance - amount : balance, balanceOf("ACC-1001"), DELTA);
        if (service.findAccount(target) != null) {
            assertEquals(ok ? 100 + amount : 100, balanceOf(target), DELTA);
        }
    }

    // ---------- Deposit ----------

    @ParameterizedTest(name = "{0}: deposit {2} on {1}")
    @CsvSource({
        "DEP01, Verified,  -50,     false",
        "DEP02, Verified,  -0.01,   false",
        "DEP03, Verified,  0,       false",
        "DEP04, Verified,  0.01,    true",
        "DEP05, Verified,  250,     true",
        "DEP06, Suspended, 50,      true",
        "DEP07, Closed,    50,      false",
    })
    void deposit(String id, String status, double amount, boolean ok) {
        bank(status, 500, "Verified");
        checkSingle(ok, controller.handleDeposit("ACC-1001", amount), 500, amount);
    }

    @Tag("known-defect")
    @ParameterizedTest(name = "{0}: deposit {2} on {1} must be refused")
    @CsvSource({
        "DEP08, Unverified, 50",
        "DEP09, Verified,   NaN",
        "DEP10, Verified,   Infinity",
    })
    void depositDefects(String id, String status, double amount) {
        bank(status, 500, "Verified");
        checkSingle(false, controller.handleDeposit("ACC-1001", amount), 500, amount);
    }

    // ---------- Withdrawal (balance 500) ----------

    @ParameterizedTest(name = "{0}: withdraw {2} on {1}")
    @CsvSource({
        "WD01, Verified,  -0.01,  false",
        "WD02, Verified,  0,      false",
        "WD03, Verified,  0.01,   true",
        "WD04, Verified,  250,    true",
        "WD05, Verified,  499.99, true",
        "WD06, Verified,  500,    true",
        "WD07, Verified,  500.01, false",
        "WD08, Suspended, 50,     false",
        "WD09, Closed,    50,     false",
    })
    void withdraw(String id, String status, double amount, boolean ok) {
        bank(status, 500, "Verified");
        checkSingle(ok, controller.handleWithdrawal("ACC-1001", amount), 500, -amount);
    }

    @Tag("known-defect")
    @ParameterizedTest(name = "WD10: withdraw on Unverified must be refused")
    @CsvSource({"50"})
    void withdrawUnverified(double amount) {
        bank("Unverified", 500, "Verified");
        checkSingle(false, controller.handleWithdrawal("ACC-1001", amount), 500, -amount);
    }

    // ---------- Transfer ----------

    @ParameterizedTest(name = "{0}: transfer {3} from {1} (balance {2}) to {4}")
    @CsvSource({
        "TR01, Verified,  5000, -0.01,   Verified,  false",
        "TR02, Verified,  5000, 0,       Verified,  false",
        "TR03, Verified,  5000, 0.01,    Verified,  true",
        "TR04, Verified,  5000, 500,     Verified,  true",
        "TR05, Verified,  5000, 999.99,  Verified,  true",
        "TR06, Verified,  5000, 1000,    Verified,  true",
        "TR07, Verified,  5000, 1000.01, Verified,  false",
        "TR08, Verified,  300,  299.99,  Verified,  true",
        "TR09, Verified,  300,  300,     Verified,  true",
        "TR10, Verified,  300,  300.01,  Verified,  false",
        "TR11, Suspended, 5000, 100,     Verified,  false",
        "TR12, Closed,    5000, 100,     Verified,  false",
        "TR13, Verified,  5000, 100,     Suspended, true",
        "TR14, Verified,  5000, 100,     Closed,    false",
    })
    void transfer(String id, String status, double balance, double amount,
                  String targetStatus, boolean ok) {
        bank(status, balance, targetStatus);
        checkTransfer(ok, "ACC-1002", amount, balance);
    }

    @ParameterizedTest(name = "TR15: transfer to an unknown account")
    @CsvSource({"ACC-9999"})
    void transferToUnknownAccount(String target) {
        bank("Verified", 5000, "Verified");
        checkTransfer(false, target, 100, 5000);
    }

    @Tag("known-defect")
    @ParameterizedTest(name = "{0}: transfer from {1} to {2} must be refused")
    @CsvSource({
        "TR16, Unverified, Verified",
        "TR17, Verified,   Unverified",
    })
    void transferUnverified(String id, String status, String targetStatus) {
        bank(status, 5000, targetStatus);
        checkTransfer(false, "ACC-1002", 100, 5000);
    }

    @ParameterizedTest(name = "TR18: {0} then {1} is within the daily limit")
    @CsvSource({"500, 500"})
    void dailyTotalAtLimit(double first, double second) {
        bank("Verified", 5000, "Verified");
        controller.handleTransfer("ACC-1001", "ACC-1002", first);
        String result = controller.handleTransfer("ACC-1001", "ACC-1002", second);
        assertEquals("Transfer successful", result);
        assertEquals(4000, balanceOf("ACC-1001"), DELTA);
    }

    @Tag("known-defect")
    @ParameterizedTest(name = "{0}: {1} then {2} exceeds the daily limit")
    @CsvSource({
        "TR19, 500, 500.01",
        "TR20, 600, 600",
    })
    void dailyTotalOverLimit(String id, double first, double second) {
        bank("Verified", 5000, "Verified");
        controller.handleTransfer("ACC-1001", "ACC-1002", first);
        String result = controller.handleTransfer("ACC-1001", "ACC-1002", second);
        assertNotEquals("Transfer successful", result);
        assertEquals(5000 - first, balanceOf("ACC-1001"), DELTA);
    }

    @Tag("known-defect")
    @ParameterizedTest(name = "TR21: exact limit error message")
    @CsvSource({"1500"})
    void transferLimitMessage(double amount) {
        bank("Verified", 5000, "Verified");
        assertEquals("Transfer failed: Check status, balance, or transfer limit ($1,000.00)",
                controller.handleTransfer("ACC-1001", "ACC-1002", amount));
    }

    // ---------- Credit score check (guidelines section 7) ----------

    @ParameterizedTest(name = "{0}: status {1}, score {2}, amount {3}")
    @CsvSource({
        "CS01, Verified,  300, 500,    true",
        "CS02, Verified,  599, 499.99, true",
        "CS03, Verified,  599, 500,    true",
        "CS04, Verified,  599, 500.01, false",
        "CS05, Verified,  600, 500.01, true",
        "CS06, Verified,  601, 800,    true",
        "CS07, Verified,  300, 800,    false",
        "CS08, Verified,  850, 800,    true",
        "CS09, Closed,    700, 50,     false",
        "CS10, Suspended, 700, 100.01, false",
    })
    void creditScore(String id, String status, int score, double amount, boolean ok) {
        assertEquals(ok, TransactionProcessor.validateTransactionMetrics(amount, 5000, status, score));
    }

    @Tag("known-defect")
    @ParameterizedTest(name = "{0}: Suspended with amount {1} must be refused")
    @CsvSource({
        "CS11, 50",
        "CS12, 100",
    })
    void creditScoreSuspended(String id, double amount) {
        assertFalse(TransactionProcessor.validateTransactionMetrics(amount, 5000, "Suspended", 700));
    }

    @Tag("known-defect")
    @ParameterizedTest(name = "{0}: score {1} must throw")
    @CsvSource({
        "CS13, 299",
        "CS14, 851",
    })
    void creditScoreOutOfRange(String id, int score) {
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> TransactionProcessor.validateTransactionMetrics(100, 5000, "Verified", score));
        assertEquals("Invalid credit score. Score must be between 300 and 850.", e.getMessage());
    }
}
