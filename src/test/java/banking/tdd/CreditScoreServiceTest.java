package banking.tdd;

import banking.CreditScoreService;
import banking.CreditScoreService.Eligibility;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Written BEFORE the implementation (TDD).
 * Rules: valid score 300-850. 300-499 DENIED, 500-649 LIMITED, 650-850 FULL.
 * canTransfer: true for LIMITED and FULL. Limits: FULL 10000, LIMITED 1000, DENIED 0.
 */
class CreditScoreServiceTest {

    private static final double DELTA = 0.0001;
    private CreditScoreService service;

    @BeforeEach
    void setUp() {
        service = new CreditScoreService();
    }

    // ---- Eligibility tiers and boundaries ----

    @Test // TDD01: lowest valid score
    void score300IsDenied() {
        assertEquals(Eligibility.DENIED, service.checkEligibility(300));
    }

    @Test // TDD02: top of DENIED tier
    void score499IsDenied() {
        assertEquals(Eligibility.DENIED, service.checkEligibility(499));
    }

    @Test // TDD03: bottom of LIMITED tier
    void score500IsLimited() {
        assertEquals(Eligibility.LIMITED, service.checkEligibility(500));
    }

    @Test // TDD04: top of LIMITED tier
    void score649IsLimited() {
        assertEquals(Eligibility.LIMITED, service.checkEligibility(649));
    }

    @Test // TDD05: bottom of FULL tier
    void score650IsFull() {
        assertEquals(Eligibility.FULL, service.checkEligibility(650));
    }

    @Test // TDD06: highest valid score
    void score850IsFull() {
        assertEquals(Eligibility.FULL, service.checkEligibility(850));
    }

    @Test // TDD07: typical mid-tier values
    void typicalScoresMapToExpectedTier() {
        assertEquals(Eligibility.DENIED, service.checkEligibility(400));
        assertEquals(Eligibility.LIMITED, service.checkEligibility(575));
        assertEquals(Eligibility.FULL, service.checkEligibility(750));
    }

    // ---- Invalid input ----

    @Test // TDD08: just below range
    void score299IsInvalid() {
        assertThrows(IllegalArgumentException.class, () -> service.checkEligibility(299));
    }

    @Test // TDD09: just above range
    void score851IsInvalid() {
        assertThrows(IllegalArgumentException.class, () -> service.checkEligibility(851));
    }

    @Test // TDD10: zero and negative
    void zeroAndNegativeScoresAreInvalid() {
        assertThrows(IllegalArgumentException.class, () -> service.checkEligibility(0));
        assertThrows(IllegalArgumentException.class, () -> service.checkEligibility(-100));
    }

    // ---- canTransfer ----

    @Test // TDD11
    void deniedScoreCannotTransfer() {
        assertFalse(service.canTransfer(499));
    }

    @Test // TDD12
    void limitedScoreCanTransfer() {
        assertTrue(service.canTransfer(500));
    }

    @Test // TDD13
    void fullScoreCanTransfer() {
        assertTrue(service.canTransfer(650));
    }

    @Test // TDD14
    void canTransferRejectsInvalidScore() {
        assertThrows(IllegalArgumentException.class, () -> service.canTransfer(851));
    }

    // ---- getTransferLimit ----

    @Test // TDD15
    void deniedLimitIsZero() {
        assertEquals(0.0, service.getTransferLimit(499), DELTA);
    }

    @Test // TDD16
    void limitedLimitIs1000() {
        assertEquals(1000.0, service.getTransferLimit(600), DELTA);
    }

    @Test // TDD17
    void fullLimitIs10000() {
        assertEquals(10000.0, service.getTransferLimit(700), DELTA);
    }

    @Test // TDD18
    void transferLimitRejectsInvalidScore() {
        assertThrows(IllegalArgumentException.class, () -> service.getTransferLimit(299));
    }
}