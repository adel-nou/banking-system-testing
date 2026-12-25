package bank;

public class ClientController {
    private static final double MAX_TRANSFER_LIMIT = 1000.00;
    private final AccountService accountService;

    public ClientController(AccountService accountService) {
        this.accountService = accountService;
    }

    public String login(String clientId, String password, String role) {
        if (clientId == null || clientId.trim().isEmpty()) {
            return "Client ID cannot be blank.";
        }
        if (!clientId.matches("^ACC-\\d{4}$")) {
            return "Invalid format. Expected format: ACC-XXXX.";
        }
        if (password == null || password.length() < 4) {
            return "Password must be at least 4 characters long.";
        }
        if (password.length() > 8) {
            return "Password cannot exceed 8 characters.";
        }
        if (!password.matches("^[a-zA-Z0-9]+$")) {
            return "Password must contain alphanumeric characters only.";
        }
        if (role == null || role.trim().isEmpty()) {
            return "Please select a user role.";
        }

        String storedPass = accountService.getPassword(clientId);
        if (storedPass == null || !storedPass.equals(password)) {
            return "Invalid Client ID or password.";
        }
        if (!role.equals(accountService.getRole(clientId))) {
            return "Selected role does not match this account.";
        }

        return role.equals("Administrator") ? "admin.html" : "dashboard.html";
    }

    public String deposit(String clientId, double amount) {
        Account acc = accountService.getAccount(clientId);
        if (acc == null) return "Account not found.";
        if (amount <= 0) return "Amount must be greater than zero.";

        if (acc.deposit(amount)) {
            return String.format("Deposit successful. New balance: $%.2f", acc.getBalance());
        }
        return "Deposit failed: Account status does not allow deposits.";
    }

    public String withdraw(String clientId, double amount, int creditScore) {
        Account acc = accountService.getAccount(clientId);
        String status = accountService.getStatus(clientId);
        if (acc == null) return "Account not found.";
        if (amount <= 0) return "Amount must be greater than zero.";

        if (!CreditScoreChecker.check(creditScore, amount, status)) {
            return "Transaction denied: Credit score below 600 threshold for high-value requests.";
        }
        if (acc.withdraw(amount)) {
            return String.format("Withdrawal successful. New balance: $%.2f", acc.getBalance());
        }
        return "Insufficient funds.";
    }

    public String transfer(String fromId, String toId, double amount, int creditScore) {
        Account fromAcc = accountService.getAccount(fromId);
        Account toAcc = accountService.getAccount(toId);
        String status = accountService.getStatus(fromId);

        if (fromAcc == null || toAcc == null) {
            return "Transfer failed: Check status, balance, or transfer limit ($1,000.00)";
        }
        if (fromId.equals(toId)) {
            return "Cannot transfer to the same account.";
        }
        if (amount <= 0 || amount > MAX_TRANSFER_LIMIT || amount > fromAcc.getBalance()) {
            return "Transfer failed: Check status, balance, or transfer limit ($1,000.00)";
        }
        if (!CreditScoreChecker.check(creditScore, amount, status)) {
            return "Transfer failed: Check status, balance, or transfer limit ($1,000.00)";
        }

        if (fromAcc.withdraw(amount) && toAcc.deposit(amount)) {
            return String.format("Transfer successful to %s. New balance: $%.2f", toId, fromAcc.getBalance());
        }
        return "Transfer failed: Check status, balance, or transfer limit ($1,000.00)";
    }
}