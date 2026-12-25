package banking;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Extension: transfer() was added in the updated code package, so it gets its own
 * suite and its own mutants (T1-T7). Source "SRC" and target "TGT" both start at
 * 100.00 and "Verified"; transfer limit 1000.00 (the ClientController default).
 */
public class AccountTransferTest {
    private static final double DELTA = 0.0001;
    private static final double LIMIT = 1000.00;
    private Account src;
    private Account tgt;

    @BeforeEach
    void setUp() {
        src = new Account("SRC", 100.00, "Verified");
        tgt = new Account("TGT", 100.00, "Verified");
    }

    private void assertBalances(double s, double t) {
        assertEquals(s, src.getBalance(), DELTA);
        assertEquals(t, tgt.getBalance(), DELTA);
    }

    @Test
    void tr01_validTransfer() {
        assertTrue(src.transfer(tgt, 50, LIMIT));
        assertBalances(50, 150);
    }

    @Test
    void tr02_zeroTransfer() {
        assertFalse(src.transfer(tgt, 0, LIMIT));
        assertBalances(100, 100);
    }

    @Test
    void tr03_negativeTransfer() {
        assertFalse(src.transfer(tgt, -10, LIMIT));
        assertBalances(100, 100);
    }

    @Test
    void tr04_transferEqualToLimit() {
        src.deposit(4900);                                   // balance 5000
        assertTrue(src.transfer(tgt, 1000, LIMIT));
        assertBalances(4000, 1100);
    }

    @Test
    void tr05_transferJustAboveLimit() {
        src.deposit(4900);
        assertFalse(src.transfer(tgt, 1000.01, LIMIT));
        assertBalances(5000, 100);
    }

    @Test
    void tr06_transferEqualToBalance() {
        assertTrue(src.transfer(tgt, 100, LIMIT));
        assertBalances(0, 200);
    }

    @Test
    void tr07_transferJustAboveBalance() {
        assertFalse(src.transfer(tgt, 100.01, LIMIT));
        assertBalances(100, 100);
    }

    @Test
    void tr08_fromSuspendedSource() {
        src.setStatus("Suspended");
        assertFalse(src.transfer(tgt, 50, LIMIT));
        assertBalances(100, 100);
    }

    @Test
    void tr09_fromClosedSource() {
        src.setStatus("Closed");
        assertFalse(src.transfer(tgt, 50, LIMIT));
        assertBalances(100, 100);
    }

    @Test
    void tr10_toClosedTarget() {
        tgt.setStatus("Closed");
        assertFalse(src.transfer(tgt, 50, LIMIT));
        assertBalances(100, 100);
    }

    @Test
    void tr11_nullTarget() {
        assertFalse(src.transfer(null, 50, LIMIT));
        assertEquals(100.00, src.getBalance(), DELTA);
    }

    @Test
    void tr12_toSuspendedTarget() {
        tgt.setStatus("Suspended");
        assertTrue(src.transfer(tgt, 50, LIMIT));            // deposit to Suspended is allowed
        assertBalances(50, 150);
    }
}