package bank;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class IntegrationTest {

    AccountService service;
    ClientController controller;

    @BeforeEach
    void setUp() {
        service = new AccountService();
        controller = new ClientController(service);
    }

    // LAYER 1: AccountService <-> Account (Bottom Cluster)
    // Goal: Make sure state transitions in Service actually
    //       update the underlying Account object.
    @Test
    void layer1_ServiceAndAccountIntegration() {
        // 1. Valid transition: Unverified -> Verified (ACC-1004)
        assertEquals("Unverified", service.getStatus("ACC-1004"));
        assertTrue(service.transition("ACC-1004", "AdminVerify"));
        assertEquals("Verified", service.getStatus("ACC-1004"));
        assertTrue(service.getAccount("ACC-1004").withdraw(100.00)); // Account now allows it

        // 2. Valid transition: Verified -> Suspended (ACC-1001)
        assertTrue(service.transition("ACC-1001", "Violation"));
        assertEquals("Suspended", service.getStatus("ACC-1001"));
        assertFalse(service.getAccount("ACC-1001").withdraw(50.00)); // Account now blocks it

        // 3. Illegal transition: Closed -> Appeal (ACC-1003)
        assertFalse(service.transition("ACC-1003", "Appeal"));
        assertEquals("Closed", service.getStatus("ACC-1003"));
    }

    // =========================================================
    // LAYER 2: ClientController <-> AccountService (Auth & Routing)
    // Goal: Make sure Controller validates inputs and talks to
    //       AccountService to check password, role, and route.
    // =========================================================
    @Test
    void layer2_ControllerAndServiceIntegration() {
        // Invalid inputs caught by Controller
        assertEquals("Client ID cannot be blank.", controller.login("", "pass123", "Client"));
        assertEquals("Invalid format. Expected format: ACC-XXXX.", controller.login("1234", "pass123", "Client"));
        assertEquals("Password must be at least 4 characters long.", controller.login("ACC-1001", "12", "Client"));
        assertEquals("Please select a user role.", controller.login("ACC-1001", "pass123", ""));

        // Valid login hits AccountService & returns correct route
        assertEquals("dashboard.html", controller.login("ACC-1001", "pass123", "Client"));
        assertEquals("admin.html", controller.login("ACC-9999", "admin123", "Administrator"));
    }

    // =========================================================
    // LAYER 3: Full Flow (Controller -> CreditScoreChecker -> Account)
    // Goal: End-to-end integration across all modules together.
    // =========================================================
    @Test
    void layer3_FullFlowIntegration() {
        // Deposit updates Account through Controller
        assertEquals("Deposit successful. New balance: $1200.00",
                controller.deposit("ACC-1001", 200.00));
        assertEquals(1200.00, service.getAccount("ACC-1001").getBalance(), 0.001);

        // Transfer > $1000 daily limit blocked by Controller
        assertEquals("Transfer failed: Check status, balance, or transfer limit ($1,000.00)",
                controller.transfer("ACC-1001", "ACC-1004", 1001.00, 750));

        // High-value transfer (> $500) blocked by CreditScoreChecker (< 600)
        assertEquals("Transfer failed: Check status, balance, or transfer limit ($1,000.00)",
                controller.transfer("ACC-1001", "ACC-1004", 600.00, 550));

        // Valid high-value transfer updates BOTH Accounts
        assertEquals("Transfer successful to ACC-1004. New balance: $600.00",
                controller.transfer("ACC-1001", "ACC-1004", 600.00, 650));
        assertEquals(600.00, service.getAccount("ACC-1001").getBalance(), 0.001);
        assertEquals(1100.00, service.getAccount("ACC-1004").getBalance(), 0.001);
    }
}