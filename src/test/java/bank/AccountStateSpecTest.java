package bank;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class AccountStateSpecTest {
    private static final double DELTA = 0.0001;

    @Test
    void unverifiedAccountShouldBlockDepositAndWithdrawPerStateMatrix() {
        Account unverified = new Account(100.00, "Unverified");
        assertFalse(unverified.deposit(50.00));
        assertFalse(unverified.withdraw(50.00));
        assertEquals(100.00, unverified.getBalance(), DELTA);
    }
}