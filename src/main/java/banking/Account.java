package banking;

public class Account { 
    private double balance; 
    private String status; // "Verified", "Suspended", "Closed" 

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

    // Added: transfer funds when sender is Verified and balance is sufficient
    public boolean transfer(Account target, double amount) {
        if (target == null || amount <= 0) return false;
        if (!"Verified".equals(status)) return false;
        if (amount > balance) return false;
        balance -= amount;
        target.balance += amount;
        return true;
    }

    // Added: getter to inspect current account status in state tests
    public String getStatus() {
        return status;
    }

    // Added: Verify -> Verified transition
    public boolean verify() {
        if (!"Unverified".equals(status)) return false;
        status = "Verified";
        return true;
    }

    // Added: Violation -> Suspended transition
    public boolean suspend() {
        if ("Closed".equals(status)) return false;
        status = "Suspended";
        return true;
    }

    // Added: Appeal -> Verified transition (from Suspended)
    public boolean appeal() {
        if (!"Suspended".equals(status)) return false;
        status = "Verified";
        return true;
    }

    // Added: AdminAction -> Closed transition
    public boolean close() {
        status = "Closed";
        return true;
    }
}
