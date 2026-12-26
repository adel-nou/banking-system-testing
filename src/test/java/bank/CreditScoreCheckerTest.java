package bank;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class CreditScoreCheckerTest {

    @Test
    void verifiedClient_highValue_goodScore_isApproved() {
        Assertions.assertTrue(CreditScoreChecker.check(650, 600.00, "Verified"));
    }

    @Test
    void verifiedClient_highValue_lowScore_isDenied() {
        assertFalse(CreditScoreChecker.check(550, 600.00, "Verified"));
    }


    @Test
    void suspendedClient_isDeniedRegardlessOfScore() {
        assertFalse(CreditScoreChecker.check(800, 100.00, "Suspended"));
    }

    @Test
    void closedClient_isDeniedRegardlessOfScore() {
        assertFalse(CreditScoreChecker.check(800, 100.00, "Closed"));
    }


    @Test
    void scoreBelowMinimum() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> CreditScoreChecker.check(299, 100.00, "Verified"));
        assertEquals("Invalid credit score. Score must be between 300 and 850.", ex.getMessage());
    }

    @Test
    void scoreAboveMaximum() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> CreditScoreChecker.check(851, 100.00, "Verified"));
        assertEquals("Invalid credit score. Score must be between 300 and 850.", ex.getMessage());
    }

    @ParameterizedTest
    @CsvSource({
            // creditScore, amount, expected
            "300, 499.99, true",    // minimum score, just below $500
            "300, 500.00, true",    // minimum score, exactly at $500
            "599, 500.00, true",    // just below score threshold, at $500
            "599, 500.01, false",   // just below score threshold, just above $500
            "600, 500.01, true",    // exactly at score threshold, just above $500
            "850, 1000.00, true",   // maximum score, high value
            "300, 500.01, false",   // minimum score, just above $500
            "650, 0.00, false",     // zero amount
            "650, -100.00, false"   // negative amount
    })
    void boundaryCases(int creditScore, double amount, boolean expected) {
        assertEquals(expected, CreditScoreChecker.check(creditScore, amount, "Verified"));
    }
}