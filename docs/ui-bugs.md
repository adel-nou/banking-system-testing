# UI Testing & Bug List (Section C)

## Handout Mockup & Built UI Findings
| ID | Source | Observation | Recommendation |
|---|---|---|---|
| UB-01 | Handout GUI v1/v2 | No Amount input field on sample screens. | Add a labelled, validated Amount input field *(fixed in `ui/dashboard.html`)*. |
| UB-02 | Handout GUI v1/v2 | No Recipient Account field for Transfer. | Add a Recipient Account input field *(fixed in `ui/dashboard.html`)*. |
| UB-03 | Handout GUI v1 | Account Status label missing on v1 (PDF p. 2). | Always display a color-coded status badge *(fixed in `ui/dashboard.html`)*. |
| UB-04 | Handout GUI v1/v2 | Name, Account #, and Balance appear editable. | Render account details as read-only text *(fixed in `ui/dashboard.html`)*. |
| UB-05 | Handout GUI v1/v2 | No distinct green/red notification styling. | Style success (green) and error (red) separately *(fixed in `ui/dashboard.html`)*. |
| UB-06 | `ui/dashboard.html` | Recipient Account field stays enabled during Deposit/Withdraw. | Disable or hide Recipient Account unless Transfer mode is active. |

## Selenium Functional UI Test Results (`BankingUITest.java`)
- **Total:** 10 | **Passed:** 10 | **Failed:** 0 (ChromeDriver, Selenium 4.27.0, JUnit 5)
- Covers login validation (`UI-01`–`UI-04`), state-dependent button disabling for `Verified`, `Suspended`, `Closed`, and `Unverified` (`UI-05`–`UI-09`), and admin transition logging (`UI-10`).