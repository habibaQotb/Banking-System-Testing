package banking;

/********** This is the RED implementation *******************************************************/
// /**
//  * STEP 1 (RED): STUB ONLY. The methods exist so the tests compile,
//  * but nothing is implemented yet, so every test must fail.
//  */
// public class CreditScoreService {

//     public boolean isTransactionApproved(int creditScore, double amount, String accountStatus) {
//         throw new UnsupportedOperationException("Not implemented yet");
//     }

//     public String getDenialMessage(int creditScore, double amount, String accountStatus) {
//         throw new UnsupportedOperationException("Not implemented yet");
//     }
// }

/********** This is the GREEN implementation *****************************************************/
// /**
//  * STEP 2 (GREEN): simplest implementation that makes the tests pass.
//  * Numbers and conditions are repeated on purpose. They get cleaned up in the refactor.
//  */
// public class CreditScoreService {

//     public boolean isTransactionApproved(int creditScore, double amount, String accountStatus) {
//         // Rule 1: only Verified accounts can make transactions
//         if (!accountStatus.equals("Verified")) {
//             return false;
//         }
//         // Rule 2: a real score is between 300 and 850
//         if (creditScore < 300 || creditScore > 850) {
//             throw new IllegalArgumentException(
//                 "Invalid credit score. Score must be between 300 and 850.");
//         }
//         // Rule 3: more than $500 needs a score of at least 600
//         if (amount > 500.0 && creditScore < 600) {
//             return false;
//         }
//         // Rule 4: the amount must be more than 0
//         if (amount <= 0) {
//             return false;
//         }
//         return true;
//     }

//     public String getDenialMessage(int creditScore, double amount, String accountStatus) {
//         // Only a low score on a large amount has a message
//         if (accountStatus.equals("Verified") && amount > 500.0 && creditScore < 600) {
//             return "Transaction denied: Credit score below 600 threshold for high-value requests.";
//         }
//         return "";
//     }
// }

/********** This is the REFACTOR implementation **************************************************/
/**
 * STEP 3 (REFACTOR): full implementation.
 * Same behavior as GREEN. Constants replace the repeated numbers and texts,
 * and each check has its own small method.
 *
 * The feature: before a transaction goes through, check the account status,
 * the client's credit score and the amount, then approve or reject it.
 */
public class CreditScoreService {

    // The only account status that is allowed to make transactions
    private static final String VERIFIED = "Verified";

    // A real credit score is between these two numbers (both included)
    private static final int MIN_SCORE = 300;
    private static final int MAX_SCORE = 850;

    // An amount above $500 is "high-value" and needs a score of at least 600
    private static final double HIGH_VALUE_THRESHOLD = 500.0; // Low-to-Medium Value Transactions (<= $500.00)
    private static final int HIGH_VALUE_MIN_SCORE = 600; // If creditScore < 600, transaction is rejected when amount > 500

    // Exact texts from the project description
    private static final String INVALID_SCORE_MESSAGE =
            "Invalid credit score. Score must be between 300 and 850.";
    private static final String DENIAL_MESSAGE =
            "Transaction denied: Credit score below 600 threshold for high-value requests.";

    /**
     * Decides if a transaction is approved (true) or rejected (false).
     * Throws IllegalArgumentException if the score is not between 300 and 850.
     */
    public boolean isTransactionApproved(int creditScore, double amount, String accountStatus) {
        // Rule 1: status is checked first, so the score does not matter if it is not Verified
        if (!isVerified(accountStatus)) {
            return false;
        }
        // Rule 2: stop with an exception if the score is not a real one
        validateScore(creditScore);

        // Rule 3: large amount with a low score
        if (isScoreTooLow(creditScore, amount)) {
            return false;
        }
        // Rule 4: approve only if the amount is more than 0
        return amount > 0; // in java 0 or less is false, more than 0 is true
    }

    /**
     * Explains why a transaction was rejected. Use it after isTransactionApproved returns false.
     * Returns empty text if the low score was not the reason.
     */
    public String getDenialMessage(int creditScore, double amount, String accountStatus) {
        if (isVerified(accountStatus) && isScoreTooLow(creditScore, amount)) {
            return DENIAL_MESSAGE;
        }
        return "";
    }

    // Closed, Suspended and Unverified accounts all give false here
    private boolean isVerified(String accountStatus) {
        return accountStatus.equals(VERIFIED);
    }

    // True only when both happen: the amount is above $500 AND the score is below 600
    private boolean isScoreTooLow(int creditScore, double amount) {
        return amount > HIGH_VALUE_THRESHOLD && creditScore < HIGH_VALUE_MIN_SCORE;
    }

    // Does nothing if the score is valid, throws if it is not
    private void validateScore(int creditScore) {
        if (creditScore < MIN_SCORE || creditScore > MAX_SCORE) {
            throw new IllegalArgumentException(INVALID_SCORE_MESSAGE);
        }
    }
}