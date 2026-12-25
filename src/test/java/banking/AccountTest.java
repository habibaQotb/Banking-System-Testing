package banking;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;


public class AccountTest {
    private static final double DELTA = 0.0001;

    // ---------- deposit ----------
    @Test void T01_validDeposit() {                       // Verified, +50
        Account a = new Account("A", 100, "Verified");
        assertTrue(a.deposit(50));
        assertEquals(150, a.getBalance(), DELTA);
    }
    @Test void T02_zeroDeposit() {                        // boundary: 0 is invalid
        Account a = new Account("A", 100, "Verified");
        assertFalse(a.deposit(0));
        assertEquals(100, a.getBalance(), DELTA);
    }
    @Test void T03_negativeDeposit() {
        Account a = new Account("A", 100, "Verified");
        assertFalse(a.deposit(-100));
        assertEquals(100, a.getBalance(), DELTA);
    }
    @Test void T04_depositClosed() {
        Account a = new Account("A", 100, "Closed");
        assertFalse(a.deposit(50));
        assertEquals(100, a.getBalance(), DELTA);
    }
    @Test void T05_smallestPositiveDeposit() {            // boundary: just above 0
        Account a = new Account("A", 100, "Verified");
        assertTrue(a.deposit(0.01));
        assertEquals(100.01, a.getBalance(), DELTA);
    }
    @Test void T06_depositSuspendedAllowedByCode() {      // documents actual behaviour
        Account a = new Account("A", 100, "Suspended");
        assertTrue(a.deposit(50));
        assertEquals(150, a.getBalance(), DELTA);
    }

    // ---------- withdraw ----------
    @Test void T07_validWithdraw() {
        Account a = new Account("A", 100, "Verified");
        assertTrue(a.withdraw(40));
        assertEquals(60, a.getBalance(), DELTA);
    }
    @Test void T08_withdrawMoreThanBalance() {
        Account a = new Account("A", 100, "Verified");
        assertFalse(a.withdraw(100.01));
        assertEquals(100, a.getBalance(), DELTA);
    }
    @Test void T09_withdrawEqualToBalance() {             // boundary: amount == balance
        Account a = new Account("A", 100, "Verified");
        assertTrue(a.withdraw(100));
        assertEquals(0, a.getBalance(), DELTA);
    }
    @Test void T10_withdrawSuspended() {                  // balance is sufficient on purpose
        Account a = new Account("A", 100, "Suspended");
        assertFalse(a.withdraw(40));
        assertEquals(100, a.getBalance(), DELTA);
    }
    @Test void T11_withdrawClosed() {                     // balance is sufficient on purpose
        Account a = new Account("A", 100, "Closed");
        assertFalse(a.withdraw(40));
        assertEquals(100, a.getBalance(), DELTA);
    }
    @Test void T12_withdrawJustBelowBalance() {           // boundary: balance - 0.01
        Account a = new Account("A", 100, "Verified");
        assertTrue(a.withdraw(99.99));
        assertEquals(0.01, a.getBalance(), DELTA);
    }
    @Test void T13_zeroWithdraw() {                       // boundary: 0 is invalid
        Account a = new Account("A", 100, "Verified");
        assertFalse(a.withdraw(0));
        assertEquals(100, a.getBalance(), DELTA);
    }
    @Test void T14_negativeWithdraw() {
        Account a = new Account("A", 100, "Verified");
        assertFalse(a.withdraw(-50));
        assertEquals(100, a.getBalance(), DELTA);
    }
}
