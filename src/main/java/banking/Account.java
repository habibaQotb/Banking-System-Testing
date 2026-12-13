package banking;

public class Account {
    private double balance;
    private String status; // "Unverified",  "Verified", "Suspended", "Closed"

    public Account(double initialBalance, String initialStatus) {
        this.balance = initialBalance;
        this.status = initialStatus;
    }

    public boolean deposit(double amount) {
        if (status.equals("Closed") || amount <= 0) return false;
        balance += amount;
        return true;
    }

    public boolean withdraw(double amount) {
        if (status.equals("Closed") || status.equals("Suspended")) return false;
        if (amount > balance) return false;
        balance -= amount;
        return true;
    }

    public double getBalance() {
        return balance;
    }

    public void setStatus(String status) {
        this.status = status;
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