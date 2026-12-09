package banking.state;

import banking.Account;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class AccountStateTest {

    private Account account;

    @BeforeEach
    void setUp() {
        // Unverified account before each state test
        account = new Account(500.0, "Unverified");
    }

    @Test
    void verifyMovesUnverifiedToVerified() {
        // test Verify -> Verified transition
        assertTrue(account.verify());
        assertEquals("Verified", account.getStatus());
        assertTrue(account.deposit(100.0));
        assertEquals(600.0, account.getBalance(), 0.01);
    }

    @Test
    void violationMovesToSuspendedAndBlocksWithdraw() {
        // test Violation -> Suspended and blocked withdrawal
        assertTrue(account.suspend());
        assertEquals("Suspended", account.getStatus());
        assertFalse(account.withdraw(50.0));
        assertEquals(500.0, account.getBalance(), 0.01);
    }

    @Test
    void appealMovesSuspendedBackToVerified() {
        // test Appeal -> Verified transition from Suspended
        account.suspend();
        assertTrue(account.appeal());
        assertEquals("Verified", account.getStatus());
        assertTrue(account.withdraw(50.0));
        assertEquals(450.0, account.getBalance(), 0.01);
    }

    @Test
    void adminActionClosesAccountAndBlocksDeposit() {
        // test AdminAction -> Closed and illegal deposit in Closed state
        account.verify();
        assertTrue(account.close());
        assertEquals("Closed", account.getStatus());
        assertFalse(account.deposit(100.0));
        assertEquals(500.0, account.getBalance(), 0.01);
    }

    @Test
    void suspendedBlocksTransferAndClosedAppealReturnsToSuspended() {
        // test Suspended blocking transfer and Closed appeal returning to Suspended
        account.verify();
        account.suspend();
        Account receiver = new Account(100.0, "Verified");

        assertFalse(account.transfer(receiver, 50.0));
        assertEquals(500.0, account.getBalance(), 0.01);

        account.close();
        assertTrue(account.appeal());
        assertEquals("Suspended", account.getStatus());
    }

    @Test
    void transferToClosedAccountIsRejected() {
        // test that transfer cannot send money into a Closed account
        account.verify();
        Account closedReceiver = new Account(100.0, "Closed");

        assertFalse(account.transfer(closedReceiver, 50.0));
        assertEquals(500.0, account.getBalance(), 0.01);
        assertEquals(100.0, closedReceiver.getBalance(), 0.01);
    }

    @Test
    void suspendRejectedWhenAlreadySuspended() {
        // test Violation is  rejected from Suspended
        account.suspend();
        assertFalse(account.suspend());
        assertEquals("Suspended", account.getStatus());
    }

    @Test
    void closeRejectedWhenAlreadyClosed() {
        // test AdminAction is rejected from Closed
        account.close();
        assertFalse(account.close());
        assertEquals("Closed", account.getStatus());
    }

    @Test
    void adminActionClosesUnverifiedAccount() {
        // test the legal transition Unverified -> Closed
        assertTrue(account.close());
        assertEquals("Closed", account.getStatus());
    }

    @Test
    void illegalTransitionsAreRejectedAndStateUnchanged() {
        // test every remaining rejected state/event combination
        Account a = new Account(500.0, "Unverified");
        assertFalse(a.appeal());
        assertEquals("Unverified", a.getStatus());

        a = new Account(500.0, "Verified");
        assertFalse(a.verify());
        assertFalse(a.appeal());
        assertEquals("Verified", a.getStatus());

        a = new Account(500.0, "Suspended");
        assertFalse(a.verify());
        assertEquals("Suspended", a.getStatus());

        a = new Account(500.0, "Closed");
        assertFalse(a.verify());
        assertFalse(a.suspend());
        assertEquals("Closed", a.getStatus());
    }
}