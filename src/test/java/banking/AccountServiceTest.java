package banking;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

class AccountServiceTest {
    private final AccountService service = new AccountService();
    private final WithdrawalAccountStub other = new WithdrawalAccountStub("A1", true);

    @ParameterizedTest
    @ValueSource(booleans = {true, false})
    void forwardsWithdrawalOnlyToMatchingAccountAndReturnsItsDecision(boolean approved) {
        WithdrawalAccountStub target = new WithdrawalAccountStub("A2", approved);
        service.addAccount(other);
        service.addAccount(target);

        assertEquals(approved, service.processWithdrawal("A2", 40.0));
        assertEquals(List.of(40.0), target.requests);
        assertTrue(other.requests.isEmpty());
    }

    @Test
    void rejectsMissingAccountWithoutCallingWithdraw() {
        service.addAccount(other);

        assertFalse(service.processWithdrawal("A2", 40.0));
        assertTrue(other.requests.isEmpty());
    }
}
