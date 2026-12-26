package bank;

import org.junit.jupiter.api.*;
import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import java.nio.file.Paths;

import static org.junit.jupiter.api.Assertions.*;

public class BankingUITest {
    private WebDriver driver;
    private String loginUrl;

    @BeforeEach
    void setUp() {
        ChromeOptions options = new ChromeOptions();
        // Remove the line below if you want to watch Chrome open live
        //options.addArguments("--headless=new");
        driver = new ChromeDriver(options);
        driver.manage().timeouts().implicitlyWait(java.time.Duration.ofSeconds(3));
        loginUrl = Paths.get("ui/login.html").toAbsolutePath().toUri().toString();
        driver.get(loginUrl);
    }

    @AfterEach
    void tearDown() {
        if (driver != null) driver.quit();
    }

    private void login(String id, String pass, String role) {
        driver.findElement(By.id("clientId")).sendKeys(id);
        driver.findElement(By.id("password")).sendKeys(pass);
        if (role != null) {
            driver.findElement(By.cssSelector("input[name='role'][value='" + role + "']")).click();
        }
        driver.findElement(By.id("loginBtn")).click();
        if ("Client".equals(role) && id.startsWith("ACC-")) {
            waitForDashboard();
        }
    }

    private void waitForDashboard() {
        new org.openqa.selenium.support.ui.WebDriverWait(driver, java.time.Duration.ofSeconds(3))
                .until(d -> !d.findElement(By.id("statusLabel")).getText().isEmpty());
    }

    @Test
    void ui01_blankClientIdShowsError() {
        login("", "pass123", "Client");
        assertEquals("Client ID cannot be blank.", driver.findElement(By.id("loginError")).getText());
    }

    @Test
    void ui02_invalidClientIdFormatShowsError() {
        login("1234", "pass123", "Client");
        assertEquals("Invalid format. Expected format: ACC-XXXX.", driver.findElement(By.id("loginError")).getText());
    }

    @Test
    void ui03_missingRoleShowsError() {
        login("ACC-1001", "pass123", null);
        assertEquals("Please select a user role.", driver.findElement(By.id("loginError")).getText());
    }

    @Test
    void ui04_clientCannotLoginAsAdmin() {
        login("ACC-1001", "pass123", "Administrator");
        assertEquals("Selected role does not match this account.", driver.findElement(By.id("loginError")).getText());
    }

    @Test
    void ui05_verifiedAccountAllButtonsEnabledAndDepositWorks() {
        login("ACC-1001", "pass123", "Client");
        assertEquals("Verified", driver.findElement(By.id("statusLabel")).getText());
        assertTrue(driver.findElement(By.id("depositBtn")).isEnabled());
        assertTrue(driver.findElement(By.id("withdrawBtn")).isEnabled());
        assertTrue(driver.findElement(By.id("transferBtn")).isEnabled());

        driver.findElement(By.id("amountInput")).sendKeys("200");
        driver.findElement(By.id("depositBtn")).click();
        assertEquals("$1200.00", driver.findElement(By.id("balanceDisplay")).getText());
    }

    @Test
    void ui06_negativeDepositShowsValidationError() {
        login("ACC-1001", "pass123", "Client");
        driver.findElement(By.id("amountInput")).sendKeys("-100");
        driver.findElement(By.id("depositBtn")).click();
        assertEquals("Amount must be greater than zero.", driver.findElement(By.id("notification")).getText());
    }

    @Test
    void ui07_suspendedAccountDisablesWithdrawAndTransfer() {
        login("ACC-1002", "pass123", "Client");
        assertEquals("Suspended", driver.findElement(By.id("statusLabel")).getText());
        assertTrue(driver.findElement(By.id("depositBtn")).isEnabled());
        assertFalse(driver.findElement(By.id("withdrawBtn")).isEnabled());
        assertFalse(driver.findElement(By.id("transferBtn")).isEnabled());
    }

    @Test
    void ui08_closedAccountDisablesAllTransactionButtons() {
        login("ACC-1003", "pass123", "Client");
        assertEquals("Closed", driver.findElement(By.id("statusLabel")).getText());
        assertFalse(driver.findElement(By.id("depositBtn")).isEnabled());
        assertFalse(driver.findElement(By.id("withdrawBtn")).isEnabled());
        assertFalse(driver.findElement(By.id("transferBtn")).isEnabled());
    }

    @Test
    void ui09_unverifiedAccountDisablesAllTransactionButtons() {
        login("ACC-1004", "pass123", "Client");
        assertEquals("Unverified", driver.findElement(By.id("statusLabel")).getText());
        assertFalse(driver.findElement(By.id("depositBtn")).isEnabled());
        assertFalse(driver.findElement(By.id("withdrawBtn")).isEnabled());
        assertFalse(driver.findElement(By.id("transferBtn")).isEnabled());
    }

    @Test
    void ui10_adminLoginRoutesToAdminPageAndLogsTransition() {
        login("ACC-9999", "admin123", "Administrator");
        assertTrue(driver.getCurrentUrl().endsWith("admin.html"));
        // Verify Sara Hassan (ACC-1004, Unverified)
        driver.findElement(By.cssSelector("tr:nth-child(4) .btn-verify")).click();
        assertTrue(driver.findElement(By.id("auditLog")).getText().contains("AdminVerify"));
    }
}