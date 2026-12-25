package banking;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

/** Run the entire JUnit suite using the test icon beside WhiteBoxTest. */
public class WhiteBoxTest {
    private static final double EPSILON = 1e-9;

    @Nested
    public class TransactionMetrics {
        @Test
        void defaultConstructorCompletesNormally() {
            assertDoesNotThrow(TransactionProcessor::new);
        }

        /*
         * Control flow for non-null status. Each row gives true and false successors.
         * Node   Predicate             True       False
         * A      Closed                reject1    B
         * B      amount <= 0           reject2    C
         * C      Suspended             D          E
         * D      amount > 100          reject3    E
         * E      score < 600           F          accept
         * F      amount > 500          reject4    accept
         * All five returns lead to one exit. V(G) = 17 - 12 + 2 = 7.
         * Treating each if as one decision gives 4 + 1 = 5 before expanding &&.
         * P1-P7 form a basis. P8 completes all feasible short-circuit paths.
         * A dash means Java skips that predicate. Suspended accounts reaching F
         * cannot exceed 500 because D has already limited the amount to 100.
         */
        @ParameterizedTest(name = "{0} [{1}] {2}, amount {3}, score {4} => {5}")
        @CsvSource({
            // ID, ABCDEF, status, amount, score, expected
            "P1, T-----, Closed,      0.01, 600, false",
            "P2, FT----, Verified,    0.00, 600, false",
            "P3, FFTT--, Suspended, 100.01, 600, false",
            "P5, FFF-F-, Verified,  500.01, 600, true",
            "P6, FFF-TT, Verified,  500.01, 599, false",
            "P7, FFF-TF, Verified,  500.00, 599, true"
        })
        void followsValidationPath(String id, String trace, String status, double amount,
                                   int score, boolean expected) {
            assertEquals(expected, TransactionProcessor.validateTransactionMetrics(
                    amount, 1000, status, score), id + " " + trace);
        }

        // Together with the basis, exercise TT, TF, FT and FF inputs for each &&.
        @ParameterizedTest
        @CsvSource({
            "Verified,   -0.01, 601, false",
            "Verified,    0.01, 601, true",
            "Verified,  100.01, 600, true",
            "Verified,  499.99, 599, true",
            "Verified,  500.01, 601, true"
        })
        void checksAdjacentValues(String status, double amount, int score, boolean expected) {
            assertEquals(expected, TransactionProcessor.validateTransactionMetrics(
                    amount, 1000, status, score));
        }

        // Section 7 rejects Suspended immediately, even on paths reaching OK.
        @Tag("known-defect")
        @ParameterizedTest(name = "{0} [{1}] Suspended, amount {2}, score {3} => false")
        @CsvSource({
            "P4, FFTFF-, 100.00, 600",
            "P8, FFTFTF, 100.00, 599",
            "Below 100, FFTFTF, 99.99, 599"
        })
        void rejectsSuspendedRegardlessOfAmount(String id, String trace, double amount, int score) {
            assertFalse(TransactionProcessor.validateTransactionMetrics(
                    amount, 1000, "Suspended", score), id + " " + trace);
        }

        @Tag("known-defect")
        @ParameterizedTest
        @ValueSource(ints = {299, 851})
        void rejectsOutOfRangeScores(int score) {
            IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
                    () -> TransactionProcessor.validateTransactionMetrics(100, 1000, "Verified", score));
            assertEquals("Invalid credit score. Score must be between 300 and 850.", error.getMessage());
        }

        @Test
        void metricsAloneDoNotCheckAvailableFunds() {
            assertTrue(TransactionProcessor.validateTransactionMetrics(50, 0, "Verified", 600));
        }
    }

    @Nested
    public class CreditScoreChecks {
        private final CreditScoreService service = new CreditScoreService();

        // Invalid scores would throw if the status guard did not return first.
        @ParameterizedTest
        @CsvSource({"Closed, 299", "Suspended, 851"})
        void statusPrecedesScoreValidation(String status, int score) {
            assertFalse(service.isTransactionApproved(score, 500.01, status));
            assertEquals("", service.getDenialMessage(score, 500.01, status));
        }

        @ParameterizedTest
        @ValueSource(ints = {299, 851})
        void eitherRangeViolationThrows(int score) {
            IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
                    () -> service.isTransactionApproved(score, 500, "Verified"));
            assertEquals("Invalid credit score. Score must be between 300 and 850.", error.getMessage());
        }

        // Exercise both sides of the high-value guard and the final amount > 0 check.
        @ParameterizedTest
        @CsvSource({
            "300,   0.00, false",
            "599, 500.00, true",
            "600, 500.01, true",
            "850, 500.01, true"
        })
        void scoreAllowsRequestUnlessAmountIsNonpositive(int score, double amount, boolean approved) {
            assertEquals(approved, service.isTransactionApproved(score, amount, "Verified"));
            assertEquals("", service.getDenialMessage(score, amount, "Verified"));
        }

        @Test
        void lowScoreOnHighValueRequestExplainsRejection() {
            assertFalse(service.isTransactionApproved(599, 500.01, "Verified"));
            assertEquals("Transaction denied: Credit score below 600 threshold for high-value requests.",
                    service.getDenialMessage(599, 500.01, "Verified"));
        }
    }

    @Nested
    public class AccountOperations {
        @ParameterizedTest
        @CsvSource({
            "Closed,    10,    false, 100",
            "Verified,  -0.01, false, 100",
            "Verified,   0,    false, 100",
            "Verified,   0.01, true,  100.01"
        })
        void depositChecksStatusAndSign(String status, double amount, boolean accepted, double after) {
            Account account = new Account("A", 100, status);
            assertEquals(accepted, account.deposit(amount));
            assertEquals(after, account.getBalance(), EPSILON);
            assertEquals(status, account.getStatus());
        }

        @ParameterizedTest
        @CsvSource({
            "Closed,     10,    false, 100",
            "Suspended,  10,    false, 100",
            "Verified,   -1,    false, 100",
            "Verified,    0,    false, 100",
            "Verified,    0.01, true,   99.99",
            "Verified,  100,    true,    0",
            "Verified,  100.01, false, 100"
        })
        void withdrawalChecksEachGuard(String status, double amount, boolean accepted, double after) {
            Account account = new Account("A", 100, status);
            assertEquals(accepted, account.withdraw(amount));
            assertEquals(after, account.getBalance(), EPSILON);
            assertEquals(status, account.getStatus());
        }

        @ParameterizedTest
        @CsvSource({
            "Closed,    Verified,   10,    200",
            "Suspended, Verified,   10,    200",
            "Verified,  Verified,   -1,    200",
            "Verified,  Verified,    0,    200",
            "Verified,  Verified,   50.01,  50",
            "Verified,  Verified,  100.01, 200",
            "Verified,  Closed,     10,    200"
        })
        void rejectedTransferLeavesBothAccountsIntact(String from, String to, double amount,
                                                      double limit) {
            Account source = new Account("A", 100, from);
            Account target = new Account("B", 25, to);
            assertFalse(source.transfer(target, amount, limit));
            assertEquals(100, source.getBalance());
            assertEquals(25, target.getBalance());
            assertEquals(from, source.getStatus());
            assertEquals(to, target.getStatus());
        }

        @Test
        void missingTargetIsRejectedWithoutChangingSource() {
            Account source = new Account("A", 100, "Verified");
            assertFalse(source.transfer(null, 10, 200));
            assertEquals("Verified", source.getStatus());
            assertEquals(100, source.getBalance());
        }

        @ParameterizedTest
        @CsvSource({
            "0.01, 200, 99.99, 25.01",
            "50,    50, 50,    75",
            "100,  200,  0,   125"
        })
        void transferMovesFundsExactlyOnce(double amount, double limit, double debitBalance,
                                            double creditBalance) {
            Account source = new Account("A", 100, "Verified");
            Account target = new Account("B", 25, "Verified");
            assertTrue(source.transfer(target, amount, limit));
            assertEquals(debitBalance, source.getBalance(), EPSILON);
            assertEquals(creditBalance, target.getBalance(), EPSILON);
            assertEquals("Verified", source.getStatus());
            assertEquals("Verified", target.getStatus());
        }

        @ParameterizedTest
        @CsvSource({
            "Unverified, Verify,      Verified",
            "Closed,     Verify,      Closed",
            "Verified,   Violation,   Suspended",
            "Closed,     Violation,   Closed",
            "Verified,   AdminAction, Closed",
            "Suspended,  AdminAction, Closed",
            "Suspended,  Appeal,      Verified",
            "Closed,     Appeal,      Closed",
            "Verified,   Unknown,     Verified"
        })
        void statusSwitchHonorsGuards(String before, String trigger, String after) {
            Account account = new Account("A", 100, before);
            account.updateStatus(trigger);
            assertEquals(after, account.getStatus());
            assertEquals(100, account.getBalance());
            assertEquals("A", account.getAccountNumber());
        }

        @Test
        void explicitStatusChangeAffectsNextWithdrawal() {
            Account account = new Account("A", 100, "Verified");
            account.setStatus("Suspended");
            assertEquals("Suspended", account.getStatus());
            assertFalse(account.withdraw(1));
            assertEquals(100, account.getBalance());
        }
    }

    @Nested
    public class ServiceAndController {
        private final AccountService service = new AccountService();
        private final ClientController controller = new ClientController(service);
        private final Account source = new Account("A", 1500, "Verified");
        private final Account target = new Account("B", 25, "Verified");

        @BeforeEach
        public void registerAccounts() {
            service.addAccount(source);
            service.addAccount(target);
        }

        @Test
        void lookupSkipsLoopForEmptyService() {
            assertNull(new AccountService().findAccount("A"));
        }

        @Test
        void lookupFindsFirstAndLaterMatchesByValueAndExhaustsOnMiss() {
            // Use a distinct String object to detect accidental reference comparisons.
            String number = String.valueOf(new char[] {'A'});
            assertSame(source, service.findAccount(number));
            assertSame(target, service.findAccount("B"));
            assertNull(service.findAccount("missing"));
        }

        @ParameterizedTest
        @CsvSource({
            "missing, 1, false, 25",
            "B,       0, false, 25",
            "B,       1, true,  26"
        })
        void depositRoutesToRequestedAccount(String number, double amount, boolean success,
                                             double after) {
            String expected = success ? "Deposit successful"
                    : "Deposit failed: Invalid amount or account closed";
            assertEquals(expected, controller.handleDeposit(number, amount));
            assertEquals(after, target.getBalance());
            assertEquals(1500, source.getBalance());
        }

        @ParameterizedTest
        @CsvSource({
            "missing,  1, false, 25",
            "B,       26, false, 25",
            "B,       25, true,   0"
        })
        void withdrawalRoutesToRequestedAccount(String number, double amount, boolean success,
                                                double after) {
            String expected = success ? "Withdrawal successful"
                    : "Withdrawal failed: Insufficient funds, suspended/closed account, or invalid amount";
            assertEquals(expected, controller.handleWithdrawal(number, amount));
            assertEquals(after, target.getBalance());
            assertEquals(1500, source.getBalance());
        }

        @ParameterizedTest
        @CsvSource({"missing, B", "A, missing"})
        void transferRequiresBothAccounts(String from, String to) {
            assertEquals("Transfer failed: Account not found", controller.handleTransfer(from, to, 10));
            assertEquals(1500, source.getBalance());
            assertEquals(25, target.getBalance());
        }

        @Test
        void controllerAcceptsExactLimit() {
            assertEquals("Transfer successful", controller.handleTransfer("A", "B", 1000));
            assertEquals(500, source.getBalance());
            assertEquals(1025, target.getBalance());
        }

        @Tag("known-defect")
        @ParameterizedTest
        @CsvSource({"1500, -0.01", "1500, 0", "1500, 1000.01", "300, 300.01"})
        void controllerReportsRejectedTransfer(double opening, double amount) {
            Account sender = new Account("C", opening, "Verified");
            service.addAccount(sender);

            String message = controller.handleTransfer("C", "B", amount);
            assertAll(
                    () -> assertEquals("Transfer failed: Check status, balance, or transfer limit ($1,000.00)",
                            message),
                    () -> assertEquals(opening, sender.getBalance()),
                    () -> assertEquals(25, target.getBalance()));
        }
    }
}
