package banking;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Mutation Testing, Task 1: original test suite for deposit() and withdraw().
 * Lab 3 style: JUnit 5, @BeforeEach setUp(), tcNN_description names.
 * Every test checks the returned boolean AND the resulting balance.
 * Fixture: account "ACC-001", balance 100.00, status "Verified".
 */
public class AccountTest {
    private static final double DELTA = 0.0001;
    private Account account;

    @BeforeEach
    void setUp() {
        account = new Account("ACC-001", 100.00, "Verified");
    }

    // ---------------- Deposit ----------------
    @Test
    void tc01_validDeposit() {
        assertTrue(account.deposit(50));
        assertEquals(150.00, account.getBalance(), DELTA);
    }

    @Test
    void tc02_zeroDeposit() {
        assertFalse(account.deposit(0));
        assertEquals(100.00, account.getBalance(), DELTA);
    }

    @Test
    void tc03_negativeDeposit() {
        assertFalse(account.deposit(-100));
        assertEquals(100.00, account.getBalance(), DELTA);
    }

    @Test
    void tc04_depositJustAboveZero() {
        assertTrue(account.deposit(0.01));
        assertEquals(100.01, account.getBalance(), DELTA);
    }

    @Test
    void tc05_depositJustBelowZero() {
        assertFalse(account.deposit(-0.01));
        assertEquals(100.00, account.getBalance(), DELTA);
    }

    @Test
    void tc06_depositToClosedAccount() {
        account.setStatus("Closed");
        assertFalse(account.deposit(50));
        assertEquals(100.00, account.getBalance(), DELTA);
    }

    @Test
    void tc07_depositToSuspendedAccount() {
        account.setStatus("Suspended");
        assertTrue(account.deposit(50));   // only Closed and amount <= 0 are rejected
        assertEquals(150.00, account.getBalance(), DELTA);
    }

    // ---------------- Withdrawal ----------------
    @Test
    void tc08_validWithdrawal() {
        assertTrue(account.withdraw(30));
        assertEquals(70.00, account.getBalance(), DELTA);
    }

    @Test
    void tc09_withdrawGreaterThanBalance() {
        assertFalse(account.withdraw(500));
        assertEquals(100.00, account.getBalance(), DELTA);
    }

    @Test
    void tc10_withdrawJustAboveBalance() {
        assertFalse(account.withdraw(100.01));
        assertEquals(100.00, account.getBalance(), DELTA);
    }

    @Test
    void tc11_withdrawEqualToBalance() {
        assertTrue(account.withdraw(100));
        assertEquals(0.00, account.getBalance(), DELTA);
    }

    @Test
    void tc12_withdrawJustBelowBalance() {
        assertTrue(account.withdraw(99.99));
        assertEquals(0.01, account.getBalance(), DELTA);
    }

    @Test
    void tc13_withdrawFromSuspendedAccount() {
        account.setStatus("Suspended");
        assertFalse(account.withdraw(30));
        assertEquals(100.00, account.getBalance(), DELTA);
    }

    @Test
    void tc14_withdrawFromClosedAccount() {
        account.setStatus("Closed");
        assertFalse(account.withdraw(30));
        assertEquals(100.00, account.getBalance(), DELTA);
    }

    // New in the updated code: withdraw() now rejects amount <= 0
    @Test
    void tc15_zeroWithdrawal() {
        assertFalse(account.withdraw(0));
        assertEquals(100.00, account.getBalance(), DELTA);
    }

    @Test
    void tc16_negativeWithdrawal() {
        assertFalse(account.withdraw(-50));
        assertEquals(100.00, account.getBalance(), DELTA);
    }

    @Test
    void tc17_withdrawJustAboveZero() {
        assertTrue(account.withdraw(0.01));
        assertEquals(99.99, account.getBalance(), DELTA);
    }

    // ---------------- Combined / state flow ----------------
    @Test
    void tc18_depositThenWithdrawSequence() {
        assertTrue(account.deposit(50));
        assertTrue(account.withdraw(120));
        assertEquals(30.00, account.getBalance(), DELTA);
    }

    @Test
    void tc19_appealRestoresWithdrawal() {
        account.setStatus("Suspended");
        assertFalse(account.withdraw(30));
        account.updateStatus("Appeal");     // Suspended -> Verified
        assertTrue(account.withdraw(30));
        assertEquals(70.00, account.getBalance(), DELTA);
    }
}