package banking;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;

class whitebox_testing {

    private static final double DELTA = 0.0001;

    // ==================== Account.deposit() ====================
    // V(G) = 2 | Branch: 2/2 (100%) | Path: 2/2 (100%)

    @Test
    void TC01_depositClosed() {
        Account a = new Account("ACC-1", 1000.0, "Closed");
        assertFalse(a.deposit(500.0));
        assertEquals(1000.0, a.getBalance(), DELTA);
    }

    @Test
    void TC02_depositValid() {
        Account a = new Account("ACC-2", 1000.0, "Verified");
        assertTrue(a.deposit(500.0));
        assertEquals(1500.0, a.getBalance(), DELTA);
    }

    // ==================== Account.withdraw() ====================
    // V(G) = 3 | Branch: 4/4 (100%) | Path: 3/3 (100%)

    @Test
    void TC03_withdrawClosed() {
        Account a = new Account("ACC-3", 1000.0, "Closed");
        assertFalse(a.withdraw(100.0));
        assertEquals(1000.0, a.getBalance(), DELTA);
    }

    @Test
    void TC04_withdrawOverdraft() {
        Account a = new Account("ACC-4", 1000.0, "Verified");
        assertFalse(a.withdraw(1500.0));
        assertEquals(1000.0, a.getBalance(), DELTA);
    }

    @Test
    void TC05_withdrawValid() {
        Account a = new Account("ACC-5", 1000.0, "Verified");
        assertTrue(a.withdraw(300.0));
        assertEquals(700.0, a.getBalance(), DELTA);
    }

    // ==================== TransactionProcessor ====================
    // V(G) = 5 | Branch: 8/8 (100%) | Path: 5/5 (100%)

    @Test
    void TP01_closedAccount() {
        assertFalse(TransactionProcessor.validateTransactionMetrics(200.0, 1000.0, "Closed", 750));
    }

    @Test
    void TP02_zeroAmount() {
        assertFalse(TransactionProcessor.validateTransactionMetrics(0.0, 1000.0, "Verified", 750));
    }

    @Test
    void TP03_suspendedOverLimit() {
        assertFalse(TransactionProcessor.validateTransactionMetrics(150.0, 1000.0, "Suspended", 750));
    }

    @Test
    void TP04_lowCreditOverLimit() {
        assertFalse(TransactionProcessor.validateTransactionMetrics(600.0, 1000.0, "Verified", 550));
    }

    @Test
    void TP05_validTransaction() {
        assertTrue(TransactionProcessor.validateTransactionMetrics(200.0, 1000.0, "Verified", 750));
    }
}
