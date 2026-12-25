
package banking;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class AccountStateTest {

    private Account account;

    @BeforeEach
    void setUp() {
        account = new Account("A-001", 500.0, "Unverified");
    }

    // 1. Initial State
    @Test
    void registerStartsUnverified() {
        assertEquals("Unverified", account.getStatus());
        assertEquals(500.0, account.getBalance(), 0.01);
    }

    // 2. Unverified -> Verified
    @Test
    void verifyUnverifiedAccount() {
        account.updateStatus("Verify");
        assertEquals("Verified", account.getStatus());
    }

    // 3. Unverified -> Closed
    @Test
    void adminClosesUnverifiedAccount() {
        account.updateStatus("AdminAction");
        assertEquals("Closed", account.getStatus());
    }

    // 4. Verified -> Suspended
    @Test
    void violationSuspendsVerified() {
        Account verified = new Account("V-001", 500.0, "Verified");
        verified.updateStatus("Violation");
        assertEquals("Suspended", verified.getStatus());
    }

    // 5. Verified -> Closed
    @Test
    void adminClosesVerified() {
        Account verified = new Account("V-002", 500.0, "Verified");
        verified.updateStatus("AdminAction");
        assertEquals("Closed", verified.getStatus());
    }

    // 6. Suspended -> Verified
    @Test
    void appealRestoresVerified() {
        Account suspended = new Account("S-001", 500.0, "Suspended");
        suspended.updateStatus("Appeal");
        assertEquals("Verified", suspended.getStatus());
    }

    // 7. Suspended -> Closed
    @Test
    void adminClosesSuspended() {
        Account suspended = new Account("S-002", 500.0, "Suspended");
        suspended.updateStatus("AdminAction");
        assertEquals("Closed", suspended.getStatus());
    }

    // 8. Closed is a terminal state
    @Test
    void closedStaysClosed() {
        Account closed = new Account("C-001", 500.0, "Closed");

        closed.updateStatus("Verify");
        closed.updateStatus("Violation");
        closed.updateStatus("AdminAction");
        closed.updateStatus("Appeal");

        assertFalse(closed.deposit(10.0));
        assertFalse(closed.withdraw(10.0));

        Account receiver = new Account("V-003", 100.0, "Verified");
        assertFalse(closed.transfer(receiver, 10.0, 1000.0));

        assertEquals("Closed", closed.getStatus());
        assertEquals(500.0, closed.getBalance(), 0.01);
    }

    // 9. Cannot transfer to a Closed account
    @Test
    void rejectTransferToClosed() {
        Account sender = new Account("V-004", 500.0, "Verified");
        Account closedReceiver = new Account("C-002", 100.0, "Closed");

        assertFalse(sender.transfer(closedReceiver, 50.0, 1000.0));

        assertEquals(500.0, sender.getBalance(), 0.01);
        assertEquals(100.0, closedReceiver.getBalance(), 0.01);
    }

    // 10. Invalid transitions from Unverified
    @Test
    void ignoreInvalidUnverifiedTriggers() {
        account.updateStatus("Violation");
        account.updateStatus("Appeal");
        account.updateStatus("Unknown");

        assertEquals("Unverified", account.getStatus());
    }

    // 11. Invalid transitions from Verified
    @Test
    void ignoreInvalidVerifiedTriggers() {
        Account verified = new Account("V-005", 500.0, "Verified");

        verified.updateStatus("Verify");
        verified.updateStatus("Appeal");
        verified.updateStatus("Unknown");

        assertEquals("Verified", verified.getStatus());
    }

    // 12. Invalid transitions from Suspended
    @Test
    void ignoreInvalidSuspendedTriggers() {
        Account suspended = new Account("S-003", 500.0, "Suspended");

        suspended.updateStatus("Verify");
        suspended.updateStatus("Violation");
        suspended.updateStatus("Unknown");

        assertEquals("Suspended", suspended.getStatus());
    }

    // 13. Unverified accounts cannot deposit, withdraw or transfer
    @Test
    void unverifiedTransactionsAreRestricted() {
        Account receiver = new Account("V-006", 100.0, "Verified");

        assertFalse(account.deposit(50.0));
        assertFalse(account.withdraw(20.0));
        assertFalse(account.transfer(receiver, 30.0, 1000.0));

        assertEquals(500.0, account.getBalance(), 0.01);
        assertEquals(100.0, receiver.getBalance(), 0.01);
    }

    // 14. Suspended accounts cannot withdraw or transfer
    @Test
    void suspendedTransactionRules() {
        Account suspended = new Account("S-004", 500.0, "Suspended");
        Account receiver = new Account("V-007", 100.0, "Verified");

        assertFalse(suspended.withdraw(50.0));
        assertFalse(suspended.transfer(receiver, 50.0, 1000.0));

        assertEquals(500.0, suspended.getBalance(), 0.01);
        assertEquals(100.0, receiver.getBalance(), 0.01);
    }

    // 15. Verified accounts can perform valid transactions
    @Test
    void verifiedTransactionsSucceed() {
        Account verified = new Account("V-008", 500.0, "Verified");
        Account receiver = new Account("V-009", 100.0, "Verified");

        assertTrue(verified.deposit(100.0));
        assertTrue(verified.withdraw(50.0));
        assertTrue(verified.transfer(receiver, 25.0, 1000.0));

        assertEquals(525.0, verified.getBalance(), 0.01);
        assertEquals(125.0, receiver.getBalance(), 0.01);
    }

    // 16. Verified accounts reject invalid withdrawals
    @Test
    void rejectInvalidVerifiedWithdrawals() {
        Account verified = new Account("V-010", 500.0, "Verified");

        assertFalse(verified.withdraw(0.0));
        assertFalse(verified.withdraw(-1.0));

        assertEquals(500.0, verified.getBalance(), 0.01);
    }
}
