package banking;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * State-based tests written for the Account API in the TA-provided source.
 * Keep this test in package banking because the supplied Account class is
 * package-private. Expected behavior follows that supplied source.
 */
class AccountStateTest {

    private Account account;

    @BeforeEach
    void setUp() {
        account = new Account("A-001", 500.0, "Unverified");
    }

    @Test
    void registerStartsUnverified() {
        assertEquals("Unverified", account.getStatus());
        assertEquals(500.0, account.getBalance(), 0.01);
    }

    @Test
    void verifyUnverifiedAccount() {
        account.updateStatus("Verify");
        assertEquals("Verified", account.getStatus());
    }

    @Test
    void adminActionClosesUnverified() {
        account.updateStatus("AdminAction"); // AdminReject for Unverified
        assertEquals("Closed", account.getStatus());
    }

    @Test
    void violationSuspendsVerified() {
        account.updateStatus("Verify");
        account.updateStatus("Violation");
        assertEquals("Suspended", account.getStatus());
    }

    @Test
    void adminActionClosesVerified() {
        account.updateStatus("Verify");
        account.updateStatus("AdminAction"); // AdminClose for Verified
        assertEquals("Closed", account.getStatus());
    }

    @Test
    void appealRestoresVerified() {
        account.updateStatus("Verify");
        account.updateStatus("Violation");
        account.updateStatus("Appeal");
        assertEquals("Verified", account.getStatus());
    }

    @Test
    void adminActionClosesSuspended() {
        account.updateStatus("Verify");
        account.updateStatus("Violation");
        account.updateStatus("AdminAction"); // AdminClose for Suspended
        assertEquals("Closed", account.getStatus());
    }

    @Test
    void closedStaysClosed() {
        Account closed = new Account("C-001", 500.0, "Closed");
        Account receiver = new Account("V-002", 100.0, "Verified");

        closed.updateStatus("Verify");
        closed.updateStatus("Violation");
        closed.updateStatus("AdminAction");
        closed.updateStatus("Appeal");
        assertFalse(closed.deposit(10.0));
        assertFalse(closed.withdraw(10.0));
        assertFalse(closed.transfer(receiver, 10.0, 1000.0));
        assertEquals("Closed", closed.getStatus());
        assertEquals(500.0, closed.getBalance(), 0.01);
    }

    @Test
    void rejectTransferToClosed() {
        account.updateStatus("Verify");
        Account closedReceiver = new Account("C-002", 100.0, "Closed");

        assertFalse(account.transfer(closedReceiver, 50.0, 1000.0));
        assertEquals(500.0, account.getBalance(), 0.01);
        assertEquals(100.0, closedReceiver.getBalance(), 0.01);
    }

    @Test
    void ignoreInvalidUnverifiedTriggers() {
        account.updateStatus("Violation");
        account.updateStatus("Appeal");
        account.updateStatus("Unknown");
        assertEquals("Unverified", account.getStatus());
    }

    @Test
    void ignoreInvalidVerifiedTriggers() {
        account.updateStatus("Verify");
        account.updateStatus("Verify");
        account.updateStatus("Appeal");
        account.updateStatus("Unknown");
        assertEquals("Verified", account.getStatus());
    }

    @Test
    void ignoreInvalidSuspendedTriggers() {
        account.updateStatus("Verify");
        account.updateStatus("Violation");
        account.updateStatus("Verify");
        account.updateStatus("Violation");
        account.updateStatus("Unknown");
        assertEquals("Suspended", account.getStatus());
    }

    @Test
    void unverifiedTransactionsMatchSource() {
        Account receiver = new Account("V-003", 100.0, "Verified");

        assertTrue(account.deposit(50.0));
        assertTrue(account.withdraw(20.0));
        assertTrue(account.transfer(receiver, 30.0, 1000.0));
        assertEquals(500.0, account.getBalance(), 0.01);
        assertEquals(130.0, receiver.getBalance(), 0.01);
    }

    @Test
    void suspendedTransactionRules() {
        account.updateStatus("Verify");
        account.updateStatus("Violation");
        Account receiver = new Account("V-004", 100.0, "Verified");

        assertTrue(account.deposit(50.0));
        assertFalse(account.withdraw(50.0));
        assertFalse(account.transfer(receiver, 50.0, 1000.0));
        assertEquals(550.0, account.getBalance(), 0.01);
        assertEquals(100.0, receiver.getBalance(), 0.01);
    }

    @Test
    void verifiedTransactionsSucceed() {
        account.updateStatus("Verify");
        Account receiver = new Account("V-005", 100.0, "Verified");

        assertTrue(account.deposit(100.0));
        assertTrue(account.withdraw(50.0));
        assertTrue(account.transfer(receiver, 25.0, 1000.0));
        assertEquals(525.0, account.getBalance(), 0.01);
        assertEquals(125.0, receiver.getBalance(), 0.01);
    }

    @Test
    void rejectInvalidVerifiedWithdrawals() {
        account.updateStatus("Verify");

        assertFalse(account.withdraw(0.0));
        assertFalse(account.withdraw(-1.0));
        assertEquals(500.0, account.getBalance(), 0.01);
    }
}
