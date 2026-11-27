package banking;

/********** This is the RED implementation ****************************************************/
// /**
//  * STEP 1 (RED): STUB ONLY. Signatures exist so the tests compile,
//  * but nothing is implemented yet, so every test must fail.
//  */

// public class CreditScoreService {

//     public enum Eligibility { FULL, LIMITED, DENIED }

//     public Eligibility checkEligibility(int score) {
//         throw new UnsupportedOperationException("Not implemented yet");
//     }

//     public boolean canTransfer(int score) {
//         throw new UnsupportedOperationException("Not implemented yet");
//     }

//     public double getTransferLimit(int score) {
//         throw new UnsupportedOperationException("Not implemented yet");
//     }
// }

/********** This is the GREEN implementation ****************************************************/
// /**
//  * STEP 2 (GREEN): simplest implementation that makes the tests pass.
// */
// public class CreditScoreService {

//     public enum Eligibility { FULL, LIMITED, DENIED }

//     public Eligibility checkEligibility(int score) {
//         if (score < 300 || score > 850) {
//             throw new IllegalArgumentException("Invalid score: " + score);
//         }
//         if (score >= 650) {
//             return Eligibility.FULL;
//         }
//         if (score >= 500) {
//             return Eligibility.LIMITED;
//         }
//         return Eligibility.DENIED;
//     }

//     public boolean canTransfer(int score) {
//         if (score < 300 || score > 850) {
//             throw new IllegalArgumentException("Invalid score: " + score);
//         }
//         return score >= 500;
//     }

//     public double getTransferLimit(int score) {
//         if (score < 300 || score > 850) {
//             throw new IllegalArgumentException("Invalid score: " + score);
//         }
//         if (score >= 650) {
//             return 10000.0;
//         }
//         if (score >= 500) {
//             return 1000.0;
//         }
//         return 0.0;
//     }
// }

/********** This is the REFACTOR implementation *************************************************/
/**
 * STEP 3 (REFACTOR): full implementation.
 * Constants replace magic numbers.
 */
public class CreditScoreService {

    public enum Eligibility { FULL, LIMITED, DENIED }

    public static final int MIN_SCORE = 300;
    public static final int MAX_SCORE = 850;
    public static final int LIMITED_THRESHOLD = 500;
    public static final int FULL_THRESHOLD = 650;

    public static final double FULL_LIMIT = 10000.0;
    public static final double LIMITED_LIMIT = 1000.0;
    public static final double DENIED_LIMIT = 0.0;

    public Eligibility checkEligibility(int score) {
        validate(score);
        if (score >= FULL_THRESHOLD) {
            return Eligibility.FULL;
        }
        if (score >= LIMITED_THRESHOLD) {
            return Eligibility.LIMITED;
        }
        return Eligibility.DENIED;
    }

    public boolean canTransfer(int score) {
        return checkEligibility(score) != Eligibility.DENIED;
    }

    public double getTransferLimit(int score) {
        switch (checkEligibility(score)) {
            case FULL:    return FULL_LIMIT;
            case LIMITED: return LIMITED_LIMIT;
            default:      return DENIED_LIMIT;
        }
    }

    private void validate(int score) {
        if (score < MIN_SCORE || score > MAX_SCORE) {
            throw new IllegalArgumentException(
                "Credit score must be between " + MIN_SCORE + " and " + MAX_SCORE + ": " + score);
        }
    }
}