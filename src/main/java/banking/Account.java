package banking;

public class Account {
    private double balance;
    private String status; // "Unverified",  "Verified", "Suspended", "Closed"

    public Account(double initialBalance, String initialStatus) {
        this.balance = initialBalance;
        this.status = initialStatus;
    }

    public boolean deposit(double amount) {
        // Suspended is view-only; transactions are allowed only when Verified.
        if (!"Verified".equals(status) || amount <= 0) return false;
        balance += amount;
        return true;
    }

    public boolean withdraw(double amount) {
        // Withdrawals are available only while the account is Verified.
        if (!"Verified".equals(status) || amount <= 0 || amount > balance) return false;
        balance -= amount;
        return true;
    }

    public double getBalance() {
        return balance;
    }

    // Added: transfer funds when the sender is Verified and the receiver is not Closed
    public boolean transfer(Account target, double amount) {
        if (target == null || amount <= 0) return false;
        if (!"Verified".equals(status)) return false;
        if (amount > balance) return false;
        if ("Closed".equals(target.status)) return false;
        balance -= amount;
        target.balance += amount;
        return true;
    }

    // Added: getter to inspect the current status in state tests
    public String getStatus() {
        return status;
    }

// Register is the constructor: new Account(balance, "Unverified")

    // AdminVerify: Unverified -> Verified
    public boolean adminVerify() {
        if (!"Unverified".equals(status)) return false;
        status = "Verified";
        return true;
    }

    // AdminReject: Unverified -> Closed
    public boolean adminReject() {
        if (!"Unverified".equals(status)) return false;
        status = "Closed";
        return true;
    }

    // Violation: Verified -> Suspended
    public boolean violation() {
        if (!"Verified".equals(status)) return false;
        status = "Suspended";
        return true;
    }

    // AdminClose:  Verified -> Closed or Suspended -> Closed
    public boolean adminClose() {
        if (!"Verified".equals(status) && !"Suspended".equals(status)) return false;
        status = "Closed";
        return true;
    }

    // Appeal: Suspended -> Verified (Closed is terminal)
    public boolean appeal() {
        if (!"Suspended".equals(status)) return false;
        status = "Verified";
        return true;
    }
}
