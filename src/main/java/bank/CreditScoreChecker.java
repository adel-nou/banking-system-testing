package bank;

public class CreditScoreChecker {

    private static final int MIN_CREDIT_SCORE = 300;
    private static final int MAX_CREDIT_SCORE = 850;
    private static final int HIGH_VALUE_SCORE_THRESHOLD = 600;
    private static final double HIGH_VALUE_LIMIT = 500.00;

    public static boolean check(int creditScore, double amount, String accountStatus) {
        if (!"Verified".equals(accountStatus)) {
            return false;
        }
        if (creditScore < MIN_CREDIT_SCORE || creditScore > MAX_CREDIT_SCORE) {
            throw new IllegalArgumentException(
                    "Invalid credit score. Score must be between 300 and 850.");
        }
        if (amount <= 0) {
            return false;
        }
        if (amount > HIGH_VALUE_LIMIT && creditScore < HIGH_VALUE_SCORE_THRESHOLD) {
            return false;
        }
        return true;
    }
}