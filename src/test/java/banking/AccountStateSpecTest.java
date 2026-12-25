package banking;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class AccountStateSpecTest {
    private static final double DELTA = 0.0001;

    @Test
    void unverifiedAccountShouldBlockDepositAndWithdrawPerStateMatrix() {
        Account unverified = new Account("ACC-T", 100.00, "Unverified");
        assertFalse(unverified.deposit(50.00));
        assertFalse(unverified.withdraw(50.00));
        assertEquals(100.00, unverified.getBalance(), DELTA);
    }

    @Test
    void verifiedAccountShouldAllowDepositAndWithdraw() {
        Account verified = new Account("ACC-T", 100.00, "Verified");
        assertTrue(verified.deposit(50.00));
        assertEquals(150.00, verified.getBalance(), DELTA);
        assertTrue(verified.withdraw(50.00));
        assertEquals(100.00, verified.getBalance(), DELTA);
    }

    @Test
    void suspendedAccountShouldBlockWithdrawAndAllowDeposit() {
        Account suspended = new Account("ACC-T", 100.00, "Suspended");
        assertFalse(suspended.withdraw(50.00));
        assertTrue(suspended.deposit(50.00));
        assertEquals(150.00, suspended.getBalance(), DELTA);
    }

    @Test
    void closedAccountShouldBlockDepositAndWithdraw() {
        Account closed = new Account("ACC-T", 100.00, "Closed");
        assertFalse(closed.deposit(50.00));
        assertFalse(closed.withdraw(50.00));
        assertEquals(100.00, closed.getBalance(), DELTA);
    }
}