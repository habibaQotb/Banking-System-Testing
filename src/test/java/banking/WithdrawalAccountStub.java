package banking;

import java.util.ArrayList;
import java.util.List;

final class WithdrawalAccountStub extends Account {
    private final boolean approved;
    final List<Double> requests = new ArrayList<>();

    WithdrawalAccountStub(String accountNumber, boolean approved) {
        super(accountNumber, 0.0, "Verified");
        this.approved = approved;
    }

    @Override
    public boolean withdraw(double amount) {
        requests.add(amount);
        return approved;
    }
}
