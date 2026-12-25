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

    // LAYER 1: AccountService <-> Account
    @Test
    void layer1_ServiceAndAccountIntegration() {
        Account acc4 = service.findAccount("ACC-1004");
        acc4.updateStatus("Verify");
        assertEquals("Verified", acc4.getStatus());
        assertTrue(service.processWithdrawal("ACC-1004", 100.0));
        assertEquals(400.0, acc4.getBalance(), DELTA);

        Account acc1 = service.findAccount("ACC-1001");
        acc1.updateStatus("Violation");
        assertFalse(service.processWithdrawal("ACC-1001", 50.0));
        acc1.updateStatus("Appeal");
        assertTrue(service.processWithdrawal("ACC-1001", 50.0));

        assertFalse(service.processDeposit("ACC-1003", 100.0)); // Closed
    }

    // LAYER 2: ClientController <-> AccountService
    @Test
    void layer2_ControllerAndServiceIntegration() {
        assertEquals("Deposit successful", controller.handleDeposit("ACC-1001", 200.0));
        assertEquals(1200.0, service.findAccount("ACC-1001").getBalance(), DELTA);

        assertEquals("Deposit failed: Invalid amount or account closed",
                controller.handleDeposit("ACC-1003", 100.0));

        assertEquals("Withdrawal successful", controller.handleWithdrawal("ACC-1001", 200.0));
        assertEquals(1000.0, service.findAccount("ACC-1001").getBalance(), DELTA);

        assertEquals("Withdrawal failed: Insufficient funds, suspended/closed account, or invalid amount",
                controller.handleWithdrawal("ACC-1002", 50.0));
    }

    // LAYER 3: Full Flow (Controller -> Service -> Account.transfer + TransactionProcessor)
    @Test
    void layer3_FullFlowIntegration() {
        service.findAccount("ACC-1004").updateStatus("Verify");
        controller.handleDeposit("ACC-1001", 500.0); // Balance = 1500.0

        // Daily limit ($1000.0) enforced
        assertEquals("Transfer failed: Check status, balance, or transfer limit ($1000.0)",
                controller.handleTransfer("ACC-1001", "ACC-1004", 1001.0));

        // Credit score check (< 600 for > $500) via TransactionProcessor
        assertFalse(TransactionProcessor.validateTransactionMetrics(
                600.0, 1500.0, "Verified", 550));
        assertTrue(TransactionProcessor.validateTransactionMetrics(
                600.0, 1500.0, "Verified", 650));

        // Valid transfer updates both accounts
        assertEquals("Transfer successful",
                controller.handleTransfer("ACC-1001", "ACC-1004", 600.0));
        assertEquals(900.0, service.findAccount("ACC-1001").getBalance(), DELTA);
        assertEquals(1100.0, service.findAccount("ACC-1004").getBalance(), DELTA);
    }
}