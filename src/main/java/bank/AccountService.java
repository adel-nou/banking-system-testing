package bank;

import java.util.HashMap;
import java.util.Map;

public class AccountService {
    private final Map<String, Account> accounts = new HashMap<>();
    private final Map<String, String> statuses = new HashMap<>();
    private final Map<String, String> roles = new HashMap<>();
    private final Map<String, String> passwords = new HashMap<>();

    public AccountService() {
        registerAccount("ACC-1001", "pass123", "Client", 1000.00, "Verified");
        registerAccount("ACC-1002", "pass123", "Client", 750.00, "Suspended");
        registerAccount("ACC-1003", "pass123", "Client", 300.00, "Closed");
        registerAccount("ACC-1004", "pass123", "Client", 500.00, "Unverified");
        registerAccount("ACC-9999", "admin123", "Administrator", 0.00, "Verified");
    }

    public void registerAccount(String id, String password, String role, double balance, String status) {
        accounts.put(id, new Account(balance, status));
        statuses.put(id, status);
        roles.put(id, role);
        passwords.put(id, password);
    }

    public Account getAccount(String id) {
        return accounts.get(id);
    }

    public String getStatus(String id) {
        return statuses.get(id);
    }

    public String getRole(String id) {
        return roles.get(id);
    }

    public String getPassword(String id) {
        return passwords.get(id);
    }

    public boolean transition(String id, String trigger) {
        String current = statuses.get(id);
        Account acc = accounts.get(id);
        if (current == null || acc == null) return false;

        String next = null;
        if ("Unverified".equals(current) && "AdminVerify".equals(trigger)) next = "Verified";
        else if ("Unverified".equals(current) && "AdminReject".equals(trigger)) next = "Closed";
        else if ("Verified".equals(current) && "Violation".equals(trigger)) next = "Suspended";
        else if ("Verified".equals(current) && "AdminClose".equals(trigger)) next = "Closed";
        else if ("Suspended".equals(current) && "Appeal".equals(trigger)) next = "Verified";
        else if ("Suspended".equals(current) && "AdminClose".equals(trigger)) next = "Closed";

        if (next == null) return false;
        statuses.put(id, next);
        acc.setStatus(next);
        return true;
    }
}