# UI Files & Functional Testing (Section C)

Self-contained HTML/CSS/JS banking UI implemented from the project Guidelines (Pages 1–3), tested with Selenium 4 + JUnit 5 in `src/test/java/bank/BankingUITest.java`.

## Pages
| File | Description |
|---|---|
| `login.html` | Client ID (`ACC-XXXX`), password (4–8 alphanumeric), role selection, and role-to-account validation. |
| `dashboard.html` | Read-only account summary, color-coded status badge, input validation, state-dependent disabled buttons, statement history, and logout. |
| `admin.html` | Account management table enforcing valid state transitions (`AdminVerify`, `AdminReject`, `Violation`, `Appeal`, `AdminClose`) with a live Audit Log. |

## Demo Accounts
| Account ID | Name | Role | Status | Password |
|---|---|---|---|---|
| `ACC-1001` | John Doe | Client | Verified | `pass123` |
| `ACC-1002` | Omar Ali | Client | Suspended | `pass123` |
| `ACC-1003` | Mona Adel | Client | Closed | `pass123` |
| `ACC-1004` | Sara Hassan | Client | Unverified | `pass123` |
| `ACC-9999` | System Admin | Administrator | Verified | `admin123` |

## Run UI Tests
Open `src/test/java/bank/BankingUITest.java` in IntelliJ and run it (or run `mvn test -Dtest=BankingUITest`). All **10/10** Selenium tests pass against Chrome.