package bank;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class AccountTest {
    private static final double DELTA = 0.0001;
    private Account account;

    @BeforeEach
    void setUp() {
        account = new Account(100.00, "Verified");
    }

    @Test
    void validDepositUpdatesBalance() {
        assertTrue(account.deposit(50.00));
        assertEquals(150.00, account.getBalance(), DELTA);
    }

    @Test
    void zeroDepositIsRejected() {
        assertFalse(account.deposit(0.00));
        assertEquals(100.00, account.getBalance(), DELTA);
    }

    @Test
    void negativeDepositIsRejected() {
        assertFalse(account.deposit(-100.00));
        assertEquals(100.00, account.getBalance(), DELTA);
    }

    @Test
    void depositOnClosedAccountIsRejected() {
        account.setStatus("Closed");
        assertFalse(account.deposit(50.00));
        assertEquals(100.00, account.getBalance(), DELTA);
    }

    @Test
    void validWithdrawalUpdatesBalance() {
        assertTrue(account.withdraw(40.00));
        assertEquals(60.00, account.getBalance(), DELTA);
    }

    @Test
    void withdrawalEqualToBalanceSucceeds() {
        assertTrue(account.withdraw(100.00));
        assertEquals(0.00, account.getBalance(), DELTA);
    }

    @Test
    void withdrawalGreaterThanBalanceIsRejected() {
        assertFalse(account.withdraw(500.00));
        assertEquals(100.00, account.getBalance(), DELTA);
    }

    @Test
    void withdrawalOnSuspendedAccountIsRejected() {
        account.setStatus("Suspended");
        assertFalse(account.withdraw(50.00));
        assertEquals(100.00, account.getBalance(), DELTA);
    }

    @Test
    void withdrawalOnClosedAccountIsRejected() {
        account.setStatus("Closed");
        assertFalse(account.withdraw(50.00));
        assertEquals(100.00, account.getBalance(), DELTA);
    }
}