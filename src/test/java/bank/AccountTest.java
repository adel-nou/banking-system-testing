package bank;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;

class AccountTest {
    @Test
    void validDepositUpdatesBalance() {
        Account account = new Account(100, "Verified");
        assertTrue(account.deposit(50));
        assertEquals(150, account.getBalance(), 0.001);
    }
}
