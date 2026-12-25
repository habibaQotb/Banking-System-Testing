package banking;

import java.util.List;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

class IntegrationTest {
    private static final String SUCCESS = "Withdrawal successful";
    private static final String FAILURE =
            "Withdrawal failed: Insufficient funds, suspended/closed account, or invalid amount";

    private final AccountService service = new AccountService();
    private final ClientController controller = new ClientController(service);

    @ParameterizedTest
    @ValueSource(booleans = {true, false})
    void topDownControllerReportsAccountDecision(boolean approved) {
        WithdrawalAccountStub account = new WithdrawalAccountStub("A2", approved);
        service.addAccount(account);

        assertEquals(approved ? SUCCESS : FAILURE, controller.handleWithdrawal("A2", 40.0));
        assertEquals(List.of(40.0), account.requests);
    }

    @ParameterizedTest
    @CsvSource({"100, true, 60", "30, false, 30"})
    void bottomUpServiceDriverChecksRealAccount(double opening, boolean approved, double expected) {
        Account account = new Account("A2", opening, "Verified");
        service.addAccount(account);

        // The JUnit driver calls the service in place of ClientController.
        assertEquals(approved, service.processWithdrawal("A2", 40.0));
        assertEquals(expected, account.getBalance());
    }

    @ParameterizedTest
    @CsvSource({"100, true, 60", "30, false, 30"})
    void combinedWithdrawalChecksMessageAndBalances(double opening, boolean approved, double expected) {
        Account other = new Account("A1", 200.0, "Verified");
        Account target = new Account("A2", opening, "Verified");
        service.addAccount(other);
        service.addAccount(target);

        assertEquals(approved ? SUCCESS : FAILURE, controller.handleWithdrawal("A2", 40.0));
        assertEquals(expected, target.getBalance());
        assertEquals(200.0, other.getBalance());
    }
}
