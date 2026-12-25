package banking.state;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class StateTransitionTest {

    private Account account;

    @BeforeEach
    void setUp() {
        // Register: a new account starts as Unverified
        account = new Account(500.0, "Unverified");
    }

    @Test
    void registerCreatesUnverifiedAccount() {
        // test Register -> Unverified
        assertEquals("Unverified", account.getStatus());
        assertEquals(500.0, account.getBalance(), 0.01);
    }

    @Test
    void adminVerifyMovesUnverifiedToVerified() {
        // test AdminVerify: Unverified -> Verified
        assertTrue(account.adminVerify());
        assertEquals("Verified", account.getStatus());
        assertTrue(account.deposit(100.0));
        assertEquals(600.0, account.getBalance(), 0.01);
    }

    @Test
    void adminRejectMovesUnverifiedToClosed() {
        // test AdminReject: Unverified -> Closed
        assertTrue(account.adminReject());
        assertEquals("Closed", account.getStatus());
        assertFalse(account.deposit(100.0));
        assertEquals(500.0, account.getBalance(), 0.01);
    }

    @Test
    void violationMovesVerifiedToSuspendedAndBlocksWithdrawAndTransfer() {
        // test Violation: Verified -> Suspended, then blocked withdraw and transfer
        account.adminVerify();
        Account receiver = new Account(100.0, "Verified");

        assertTrue(account.violation());
        assertEquals("Suspended", account.getStatus());
        assertFalse(account.withdraw(50.0));
        assertFalse(account.transfer(receiver, 50.0));
        assertEquals(500.0, account.getBalance(), 0.01);
        assertEquals(100.0, receiver.getBalance(), 0.01);
    }

    @Test
    void adminCloseMovesVerifiedToClosed() {
        // test AdminClose: Verified -> Closed
        account.adminVerify();
        assertTrue(account.adminClose());
        assertEquals("Closed", account.getStatus());
    }

    @Test
    void appealMovesSuspendedBackToVerified() {
        // test Appeal: Suspended -> Verified
        account.adminVerify();
        account.violation();
        assertTrue(account.appeal());
        assertEquals("Verified", account.getStatus());
        assertTrue(account.withdraw(50.0));
        assertEquals(450.0, account.getBalance(), 0.01);
    }

    @Test
    void adminCloseMovesSuspendedToClosed() {
        // test AdminClose: Suspended -> Closed
        account.adminVerify();
        account.violation();
        assertTrue(account.adminClose());
        assertEquals("Closed", account.getStatus());
        assertFalse(account.withdraw(50.0));
        assertEquals(500.0, account.getBalance(), 0.01);
    }

    @Test
    void closedIsTerminalAndBlocksEverything() {
        // test Closed: all operations and all five events are rejected
        Account closed = new Account(500.0, "Closed");
        Account receiver = new Account(100.0, "Verified");

        assertFalse(closed.deposit(100.0));
        assertFalse(closed.withdraw(50.0));
        assertFalse(closed.transfer(receiver, 50.0));
        assertFalse(closed.adminVerify());
        assertFalse(closed.adminReject());
        assertFalse(closed.violation());
        assertFalse(closed.adminClose());
        assertFalse(closed.appeal());
        assertEquals("Closed", closed.getStatus());
        assertEquals(500.0, closed.getBalance(), 0.01);
    }

    @Test
    void transferToClosedAccountIsRejected() {
        // test that transfer cannot send money into a Closed account
        account.adminVerify();
        Account closedReceiver = new Account(100.0, "Closed");

        assertFalse(account.transfer(closedReceiver, 50.0));
        assertEquals(500.0, account.getBalance(), 0.01);
        assertEquals(100.0, closedReceiver.getBalance(), 0.01);
    }

    @Test
    void illegalEventsFromUnverifiedAreRejected() {
        // test Unverified rejects Violation, AdminClose and Appeal
        assertFalse(account.violation());
        assertFalse(account.adminClose());
        assertFalse(account.appeal());
        assertEquals("Unverified", account.getStatus());
    }

    @Test
    void illegalEventsFromVerifiedAreRejected() {
        // test Verified rejects AdminVerify, AdminReject and Appeal
        account.adminVerify();
        assertFalse(account.adminVerify());
        assertFalse(account.adminReject());
        assertFalse(account.appeal());
        assertEquals("Verified", account.getStatus());
    }

    @Test
    void illegalEventsFromSuspendedAreRejected() {
        // test  Suspended rejects AdminVerify, AdminReject and Violation
        account.adminVerify();
        account.violation();
        assertFalse(account.adminVerify());
        assertFalse(account.adminReject());
        assertFalse(account.violation());
        assertEquals("Suspended", account.getStatus());
    }

    @Test
    void unverifiedBlocksDepositWithdrawAndTransfer() {
        Account receiver = new Account(100.0, "Verified");

        assertFalse(account.deposit(50.0));
        assertFalse(account.withdraw(50.0));
        assertFalse(account.transfer(receiver, 50.0));
        assertEquals(500.0, account.getBalance(), 0.01);
        assertEquals(100.0, receiver.getBalance(), 0.01);
        assertEquals("Unverified", account.getStatus());
    }

    @Test
    void suspendedBlocksDepositWithdrawAndTransfer() {
        account.adminVerify();
        account.violation();
        Account receiver = new Account(100.0, "Verified");

        assertFalse(account.deposit(50.0));
        assertFalse(account.withdraw(50.0));
        assertFalse(account.transfer(receiver, 50.0));
        assertEquals(500.0, account.getBalance(), 0.01);
        assertEquals(100.0, receiver.getBalance(), 0.01);
        assertEquals("Suspended", account.getStatus());
    }

    @Test
    void verifiedAllowsDepositWithdrawAndTransfer() {
        account.adminVerify();
        Account receiver = new Account(100.0, "Verified");

        assertTrue(account.deposit(100.0));
        assertTrue(account.withdraw(50.0));
        assertTrue(account.transfer(receiver, 25.0));
        assertEquals(525.0, account.getBalance(), 0.01);
        assertEquals(125.0, receiver.getBalance(), 0.01);
    }

    @Test
    void verifiedWithdrawRejectsZeroAndNegativeAmounts() {
        account.adminVerify();

        assertFalse(account.withdraw(0.0));
        assertFalse(account.withdraw(-1.0));
        assertEquals(500.0, account.getBalance(), 0.01);
    }
}
