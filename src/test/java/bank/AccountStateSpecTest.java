package bank;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class AccountStateSpecTest {

    private Account targetVerified;

    @BeforeEach
    void setUp() {
        targetVerified = new Account("ACC-9999", 500.0, "Verified");
    }

    // ==================== VALID TRANSITIONS ====================

    @Test
    void testST02_Unverified_Verify_ToVerified() {
        Account acc = new Account("ACC-1001", 0.0, "Unverified");
        acc.updateStatus("Verify");
        assertEquals("Verified", acc.getStatus());
    }

    @Test
    void testST06_Verified_Violation_ToSuspended() {
        Account acc = new Account("ACC-1002", 1000.0, "Verified");
        acc.updateStatus("Violation");
        assertEquals("Suspended", acc.getStatus());
    }

    @Test
    void testST07_Verified_AdminAction_ToClosed() {
        Account acc = new Account("ACC-1003", 1000.0, "Verified");
        acc.updateStatus("AdminAction");
        assertEquals("Closed", acc.getStatus());
    }

    @Test
    void testST10_Suspended_Appeal_ToVerified() {
        Account acc = new Account("ACC-1004", 1000.0, "Suspended");
        acc.updateStatus("Appeal");
        assertEquals("Verified", acc.getStatus());
    }

    @Test
    void testST11_Suspended_AdminAction_ToClosed() {
        Account acc = new Account("ACC-1005", 1000.0, "Suspended");
        acc.updateStatus("AdminAction");
        assertEquals("Closed", acc.getStatus());
    }

    // ==================== ILLEGAL TRANSITIONS ====================

    @Test
    void testST04_Unverified_Violation_RemainsUnverified() {
        Account acc = new Account("ACC-1006", 0.0, "Unverified");
        acc.updateStatus("Violation");
        assertEquals("Unverified", acc.getStatus());
    }

    @Test
    void testST05_Unverified_Appeal_RemainsUnverified() {
        Account acc = new Account("ACC-1007", 0.0, "Unverified");
        acc.updateStatus("Appeal");
        assertEquals("Unverified", acc.getStatus());
    }

    @Test
    void testST09_Verified_Appeal_RemainsVerified() {
        Account acc = new Account("ACC-1008", 1000.0, "Verified");
        acc.updateStatus("Appeal");
        assertEquals("Verified", acc.getStatus());
    }

    @Test
    void testST12_Suspended_Violation_RemainsSuspended() {
        Account acc = new Account("ACC-1009", 1000.0, "Suspended");
        acc.updateStatus("Violation");
        assertEquals("Suspended", acc.getStatus());
    }

    @Test
    void testST13_Suspended_Verify_RemainsSuspended() {
        Account acc = new Account("ACC-1010", 1000.0, "Suspended");
        acc.updateStatus("Verify");
        assertEquals("Suspended", acc.getStatus());
    }

    @Test
    void testST14_15_16_Closed_AllTransitionsBlocked() {
        Account acc = new Account("ACC-1011", 500.0, "Closed");
        acc.updateStatus("Verify");
        assertEquals("Closed", acc.getStatus());
        acc.updateStatus("Violation");
        assertEquals("Closed", acc.getStatus());
        acc.updateStatus("Appeal");
        assertEquals("Closed", acc.getStatus());
    }

    @Test
    void testST18_UnknownTrigger_NoChange() {
        Account acc = new Account("ACC-1012", 500.0, "Verified");
        acc.updateStatus("InvalidTrigger");
        assertEquals("Verified", acc.getStatus());
    }

    // ==================== STATE-DEPENDENT ACTIONS ====================

    @Test
    void testSA01_02_03_Unverified_ActionsBlocked_ExpectedToFailDueToBug() {
        Account acc = new Account("ACC-2001", 500.0, "Unverified");
        assertFalse(acc.deposit(100.0), "Defect: Unverified should block deposit()");
        assertFalse(acc.withdraw(100.0), "Defect: Unverified should block withdraw()");
        assertFalse(acc.transfer(targetVerified, 100.0, 1000.0), "Defect: Unverified should block transfer()");
    }

    @Test
    void testSA04_05_06_Verified_AllActionsAllowed() {
        Account acc = new Account("ACC-2002", 500.0, "Verified");
        assertTrue(acc.deposit(100.0));
        assertTrue(acc.withdraw(100.0));
        assertTrue(acc.transfer(targetVerified, 100.0, 1000.0));
        assertEquals(400.0, acc.getBalance(), 0.001);
        assertEquals(600.0, targetVerified.getBalance(), 0.001);
    }

    @Test
    void testSA07_08_09_Suspended_WithdrawAndTransferBlocked() {
        Account acc = new Account("ACC-2003", 500.0, "Suspended");
        assertTrue(acc.deposit(100.0));
        assertFalse(acc.withdraw(100.0));
        assertFalse(acc.transfer(targetVerified, 100.0, 1000.0));
        assertEquals(600.0, acc.getBalance(), 0.001);
    }

    @Test
    void testSA10_11_12_Closed_AllActionsBlocked() {
        Account acc = new Account("ACC-2004", 500.0, "Closed");
        assertFalse(acc.deposit(100.0));
        assertFalse(acc.withdraw(100.0));
        assertFalse(acc.transfer(targetVerified, 100.0, 1000.0));
        assertEquals(500.0, acc.getBalance(), 0.001);
    }
}