package banking;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/**
 * Tests for the Client Credit Score Check (section 7 of the project description).
 * Written BEFORE the implementation (TDD). Each test covers one rule.
 * Each CSV row is one test case.
 */
class CreditScoreServiceTest {

    // Written out in full so a typo in the service's messages makes a test fail.
    private static final String INVALID_SCORE_MESSAGE =
            "Invalid credit score. Score must be between 300 and 850.";
    private static final String DENIAL_MESSAGE =
            "Transaction denied: Credit score below 600 threshold for high-value requests.";

    private CreditScoreService service;

    @BeforeEach
    void setUp() {
        service = new CreditScoreService();
    }

    // ---- Rule 1: only Verified accounts are accepted ----

    @ParameterizedTest(name = "{2} account, score {0}, amount {1} -> rejected")
    @CsvSource({
        // score, amount, status
        "700, 100, Closed",
        "700, 100, Suspended",
        "700, 100, Unverified",   // assumption: not listed in section 7
        "299, 100, Closed",       // status is checked before the score range
        "851, 100, Suspended"
    })
    void rejectsAccountsThatAreNotVerified(int score, double amount, String status) {
        assertFalse(service.isTransactionApproved(score, amount, status));
    }

    // ---- Rule 2: the score must be between 300 and 850 ----

    @ParameterizedTest(name = "score {0}, amount {1} -> exception")
    @CsvSource({
        // score, amount
        "299, 100",
        "851, 100",
        "299, 500.01",
        "851, 500.01",
        "0, 100",
        "-100, 100"
    })
    void throwsForScoreOutsideValidRange(int score, double amount) {
        IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
                () -> service.isTransactionApproved(score, amount, "Verified"));
        assertEquals(INVALID_SCORE_MESSAGE, error.getMessage());
    }

    // ---- Rule 3: up to $500 is approved for any valid score ----

    @ParameterizedTest(name = "score {0}, amount {1} -> approved")
    @CsvSource({
        // score, amount
        "300, 0.01",
        "300, 499.99",
        "300, 500",
        "599, 500",
        "850, 500"
    })
    void approvesLowToMediumAmountForAnyValidScore(int score, double amount) {
        assertTrue(service.isTransactionApproved(score, amount, "Verified"));
    }

    // ---- Rule 3: above $500 needs a score of at least 600 ----

    @ParameterizedTest(name = "score {0}, amount {1} -> approved: {2}")
    @CsvSource({
        // score, amount, approved
        "300, 500.01, false",
        "599, 500.01, false",
        "600, 500.01, true",
        "601, 500.01, true",
        "850, 500.01, true",
        "599, 1000,   false",
        "600, 1000,   true"
    })
    void highValueAmountDependsOnScoreThreshold(int score, double amount, boolean approved) {
        assertEquals(approved, service.isTransactionApproved(score, amount, "Verified"));
    }

    // ---- Rule 4: the amount must be more than 0 (assumption, from section 4) ----

    @ParameterizedTest(name = "amount {0} -> rejected")
    @CsvSource({"0", "-0.01", "-100"})
    void rejectsZeroAndNegativeAmounts(double amount) {
        assertFalse(service.isTransactionApproved(700, amount, "Verified"));
    }

    // ---- Denial message: shown when the low score is the reason ----

    @ParameterizedTest(name = "score {0}, amount {1} -> denial message")
    @CsvSource({
        // score, amount
        "300, 500.01",
        "599, 500.01"
    })
    void explainsDenialCausedByLowScore(int score, double amount) {
        assertEquals(DENIAL_MESSAGE, service.getDenialMessage(score, amount, "Verified"));
    }

    // ---- Denial message: empty when the score is not the reason ----

    @ParameterizedTest(name = "{2} account, score {0}, amount {1} -> no message")
    @CsvSource({
        // score, amount, status
        "600, 500.01, Verified",  // approved
        "599, 500,    Verified",  // approved
        "599, 0,      Verified",  // rejected because of the amount
        "599, 500.01, Closed"     // rejected because of the status
    })
    void givesNoMessageWhenScoreIsNotTheReason(int score, double amount, String status) {
        assertEquals("", service.getDenialMessage(score, amount, status));
    }
}