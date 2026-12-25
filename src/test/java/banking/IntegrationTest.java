package banking;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class IntegrationTest {

    private static final double DELTA = 0.0001;

    private AccountService service;
    private ClientController controller;

    @BeforeEach
    void setUp() {
        service = new AccountService();
        service.addAccount(new Account("ACC-1001", 1000.0, "Verified"));
        service.addAccount(new Account("ACC-1002", 750.0, "Suspended"));
        service.addAccount(new Account("ACC-1003", 300.0, "Closed"));
        service.addAccount(new Account("ACC-1004", 500.0, "Unverified"));
        controller = new ClientController(service);
    }

    // =========================================================================
    // LAYER 1: AccountService <-> Account (Bottom Cluster)
    // =========================================================================

    @Test
    void layer1_findAccountAndProcessTransactions() {
        // Lookup existing and missing accounts
        Account verified = service.findAccount("ACC-1001");
        assertNotNull(verified);
        assertEquals("Verified", verified.getStatus());
        assertEquals(1000.0, verified.getBalance(), DELTA);
        assertNull(service.findAccount("ACC-9999"));

        // processDeposit across statuses and invalid inputs
        assertTrue(service.processDeposit("ACC-1001", 200.0));
        assertEquals(1200.0, service.findAccount("ACC-1001").getBalance(), DELTA);

        assertTrue(service.processDeposit("ACC-1002", 100.0)); // Suspended still allows deposit
        assertEquals(850.0, service.findAccount("ACC-1002").getBalance(), DELTA);

        assertFalse(service.processDeposit("ACC-1003", 100.0)); // Closed rejects deposit
        assertEquals(300.0, service.findAccount("ACC-1003").getBalance(), DELTA);

        assertFalse(service.processDeposit("ACC-1001", 0.0));
        assertFalse(service.processDeposit("ACC-1001", -50.0));
        assertFalse(service.processDeposit("ACC-9999", 50.0));
        assertEquals(1200.0, service.findAccount("ACC-1001").getBalance(), DELTA);

        // processWithdrawal across statuses and invalid inputs
        assertTrue(service.processWithdrawal("ACC-1001", 200.0));
        assertEquals(1000.0, service.findAccount("ACC-1001").getBalance(), DELTA);

        assertFalse(service.processWithdrawal("ACC-1002", 50.0)); // Suspended rejects withdrawal
        assertEquals(850.0, service.findAccount("ACC-1002").getBalance(), DELTA);

        assertFalse(service.processWithdrawal("ACC-1003", 50.0)); // Closed rejects withdrawal
        assertEquals(300.0, service.findAccount("ACC-1003").getBalance(), DELTA);

        assertFalse(service.processWithdrawal("ACC-1001", 1500.0)); // Overdraft
        assertFalse(service.processWithdrawal("ACC-1001", 0.0));
        assertFalse(service.processWithdrawal("ACC-1001", -25.0));
        assertFalse(service.processWithdrawal("ACC-9999", 50.0));
        assertEquals(1000.0, service.findAccount("ACC-1001").getBalance(), DELTA);
    }

    @Test
    void layer1_updateStatusTriggersPropagateToServiceOperations() {
        // Verify: Unverified -> Verified
        Account unverified = service.findAccount("ACC-1004");
        unverified.updateStatus("Verify");
        assertEquals("Verified", unverified.getStatus());
        assertTrue(service.processWithdrawal("ACC-1004", 100.0));
        assertEquals(400.0, unverified.getBalance(), DELTA);

        // Violation: Verified -> Suspended (blocks withdrawal, allows deposit)
        Account verified = service.findAccount("ACC-1001");
        verified.updateStatus("Violation");
        assertEquals("Suspended", verified.getStatus());
        assertFalse(service.processWithdrawal("ACC-1001", 50.0));
        assertTrue(service.processDeposit("ACC-1001", 50.0));
        assertEquals(1050.0, verified.getBalance(), DELTA);

        // Appeal: Suspended -> Verified (restores withdrawal)
        verified.updateStatus("Appeal");
        assertEquals("Verified", verified.getStatus());
        assertTrue(service.processWithdrawal("ACC-1001", 50.0));
        assertEquals(1000.0, verified.getBalance(), DELTA);

        // AdminAction: transitions to Closed (blocks both deposit and withdrawal)
        Account suspended = service.findAccount("ACC-1002");
        suspended.updateStatus("AdminAction");
        assertEquals("Closed", suspended.getStatus());
        assertFalse(service.processDeposit("ACC-1002", 100.0));
        assertFalse(service.processWithdrawal("ACC-1002", 100.0));
        assertEquals(750.0, suspended.getBalance(), DELTA);

        // Invalid / inapplicable triggers leave status unchanged
        Account closed = service.findAccount("ACC-1003");
        closed.updateStatus("Appeal");
        closed.updateStatus("Verify");
        closed.updateStatus("InvalidTrigger");
        assertEquals("Closed", closed.getStatus());
    }

    // =========================================================================
    // LAYER 2: ClientController <-> AccountService
    // =========================================================================

    @Test
    void layer2_controllerHandleDepositIntegration() {
        // Valid deposit
        assertEquals("Deposit successful", controller.handleDeposit("ACC-1001", 250.0));
        assertEquals(1250.0, service.findAccount("ACC-1001").getBalance(), DELTA);

        // Closed account rejected
        assertEquals("Deposit failed: Invalid amount or account closed",
                controller.handleDeposit("ACC-1003", 100.0));
        assertEquals(300.0, service.findAccount("ACC-1003").getBalance(), DELTA);

        // Invalid amounts rejected
        assertEquals("Deposit failed: Invalid amount or account closed",
                controller.handleDeposit("ACC-1001", 0.0));
        assertEquals("Deposit failed: Invalid amount or account closed",
                controller.handleDeposit("ACC-1001", -100.0));
        assertEquals(1250.0, service.findAccount("ACC-1001").getBalance(), DELTA);

        // Account not found
        assertEquals("Deposit failed: Invalid amount or account closed",
                controller.handleDeposit("ACC-4040", 100.0));
    }

    @Test
    void layer2_controllerHandleWithdrawalIntegration() {
        // Valid withdrawal
        assertEquals("Withdrawal successful", controller.handleWithdrawal("ACC-1001", 200.0));
        assertEquals(800.0, service.findAccount("ACC-1001").getBalance(), DELTA);

        // Suspended account rejected
        assertEquals("Withdrawal failed: Insufficient funds, suspended/closed account, or invalid amount",
                controller.handleWithdrawal("ACC-1002", 100.0));
        assertEquals(750.0, service.findAccount("ACC-1002").getBalance(), DELTA);

        // Closed account rejected
        assertEquals("Withdrawal failed: Insufficient funds, suspended/closed account, or invalid amount",
                controller.handleWithdrawal("ACC-1003", 50.0));
        assertEquals(300.0, service.findAccount("ACC-1003").getBalance(), DELTA);

        // Overdraft rejected
        assertEquals("Withdrawal failed: Insufficient funds, suspended/closed account, or invalid amount",
                controller.handleWithdrawal("ACC-1001", 900.0));
        assertEquals(800.0, service.findAccount("ACC-1001").getBalance(), DELTA);

        // Invalid amounts rejected
        assertEquals("Withdrawal failed: Insufficient funds, suspended/closed account, or invalid amount",
                controller.handleWithdrawal("ACC-1001", 0.0));
        assertEquals("Withdrawal failed: Insufficient funds, suspended/closed account, or invalid amount",
                controller.handleWithdrawal("ACC-1001", -50.0));
        assertEquals(800.0, service.findAccount("ACC-1001").getBalance(), DELTA);

        // Account not found
        assertEquals("Withdrawal failed: Insufficient funds, suspended/closed account, or invalid amount",
                controller.handleWithdrawal("ACC-4040", 100.0));
    }

    // =========================================================================
    // LAYER 3: Full Flow (ClientController -> AccountService -> Account.transfer
    //          + TransactionProcessor.validateTransactionMetrics)
    // =========================================================================

    @Test
    void layer3_controllerHandleTransferIntegration() {
        // Prepare accounts: verify ACC-1004 and top up ACC-1001 to $1500.0 to isolate the $1000.0 daily limit
        service.findAccount("ACC-1004").updateStatus("Verify");
        assertEquals("Deposit successful", controller.handleDeposit("ACC-1001", 500.0));
        assertEquals(1500.0, service.findAccount("ACC-1001").getBalance(), DELTA);

        // Transfer > $1000.0 daily limit is blocked even when balance is sufficient
        assertEquals("Transfer failed: Check status, balance, or transfer limit ($1000.0)",
                controller.handleTransfer("ACC-1001", "ACC-1004", 1000.01));
        assertEquals(1500.0, service.findAccount("ACC-1001").getBalance(), DELTA);
        assertEquals(500.0, service.findAccount("ACC-1004").getBalance(), DELTA);

        // Valid transfer updates both source and target balances
        assertEquals("Transfer successful",
                controller.handleTransfer("ACC-1001", "ACC-1004", 600.0));
        assertEquals(900.0, service.findAccount("ACC-1001").getBalance(), DELTA);
        assertEquals(1100.0, service.findAccount("ACC-1004").getBalance(), DELTA);

        // Transfer to closed account is blocked
        assertEquals("Transfer failed: Check status, balance, or transfer limit ($1000.0)",
                controller.handleTransfer("ACC-1001", "ACC-1003", 100.0));
        assertEquals(900.0, service.findAccount("ACC-1001").getBalance(), DELTA);
        assertEquals(300.0, service.findAccount("ACC-1003").getBalance(), DELTA);

        // Transfer with missing target or missing source returns account not found
        assertEquals("Transfer failed: Account not found",
                controller.handleTransfer("ACC-1001", "ACC-9999", 100.0));
        assertEquals("Transfer failed: Account not found",
                controller.handleTransfer("ACC-9999", "ACC-1001", 100.0));

        // Transfer from suspended account is blocked
        assertEquals("Transfer failed: Check status, balance, or transfer limit ($1000.0)",
                controller.handleTransfer("ACC-1002", "ACC-1001", 100.0));
        assertEquals(750.0, service.findAccount("ACC-1002").getBalance(), DELTA);
        assertEquals(900.0, service.findAccount("ACC-1001").getBalance(), DELTA);

        // Transfer exceeding balance or with non-positive amount is blocked
        assertEquals("Transfer failed: Check status, balance, or transfer limit ($1000.0)",
                controller.handleTransfer("ACC-1001", "ACC-1004", 950.0));
        assertEquals("Transfer failed: Check status, balance, or transfer limit ($1000.0)",
                controller.handleTransfer("ACC-1001", "ACC-1004", 0.0));
        assertEquals(900.0, service.findAccount("ACC-1001").getBalance(), DELTA);
        assertEquals(1100.0, service.findAccount("ACC-1004").getBalance(), DELTA);
    }

    @Test
    void layer3_transactionProcessorMetricsWithLiveAccounts() {
        Account verified = service.findAccount("ACC-1001");
        Account suspended = service.findAccount("ACC-1002");
        Account closed = service.findAccount("ACC-1003");
        Account target = service.findAccount("ACC-1004");
        target.updateStatus("Verify");

        // Closed account always rejected
        assertFalse(TransactionProcessor.validateTransactionMetrics(
                100.0, closed.getBalance(), closed.getStatus(), 750));

        // Non-positive amount rejected
        assertFalse(TransactionProcessor.validateTransactionMetrics(
                0.0, verified.getBalance(), verified.getStatus(), 750));
        assertFalse(TransactionProcessor.validateTransactionMetrics(
                -50.0, verified.getBalance(), verified.getStatus(), 750));

        // Suspended account: amount > $100 rejected, amount <= $100 allowed
        assertFalse(TransactionProcessor.validateTransactionMetrics(
                150.0, suspended.getBalance(), suspended.getStatus(), 750));
        assertTrue(TransactionProcessor.validateTransactionMetrics(
                100.0, suspended.getBalance(), suspended.getStatus(), 750));

        // High-value (> $500) with low credit score (< 600) rejected
        assertFalse(TransactionProcessor.validateTransactionMetrics(
                600.0, verified.getBalance(), verified.getStatus(), 550));

        // High-value (> $500) with sufficient credit score (>= 600) approved and executed via controller
        assertTrue(TransactionProcessor.validateTransactionMetrics(
                600.0, verified.getBalance(), verified.getStatus(), 600));
        assertEquals("Transfer successful",
                controller.handleTransfer("ACC-1001", "ACC-1004", 600.0));
        assertEquals(400.0, verified.getBalance(), DELTA);
        assertEquals(1100.0, target.getBalance(), DELTA);
    }
}
