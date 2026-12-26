package bank;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class AccountDefectTest {
    private static final double DELTA = 0.0001;
    private bank.Account account;

    @BeforeEach
    void setUp() {
        account = new Account("ACC-1001", 100.00, "Verified");
    }

    @Test
    void bb_negativeWithdrawalShouldBeRejected() {
        assertFalse(account.withdraw(-50.00));
        assertEquals(100.00, account.getBalance(), DELTA);
    }

    @Test
    void bb_zeroWithdrawalShouldBeRejected() {
        assertFalse(account.withdraw(0.00));
        assertEquals(100.00, account.getBalance(), DELTA);
    }
}