# State-Based Testing

## Account Lifecycle Transitions (Guidelines Matrix)
| State | Event / Action | Expected | Next State | Actual (`Account.java`) |
|---|---|---|---|---|
| [Initial] | Register | Account created | Unverified | Unverified (via constructor) |
| Unverified | AdminVerify | Allow | Verified | Not implemented (`setStatus` only) |
| Unverified | AdminReject | Allow | Closed | Not implemented (`setStatus` only) |
| Verified | Violation | Allow | Suspended | Not implemented (`setStatus` only) |
| Verified | AdminClose | Allow | Closed | Not implemented (`setStatus` only) |
| Suspended | Appeal | Allow | Verified | Not implemented (`setStatus` only) |
| Suspended | AdminClose | Allow | Closed | Not implemented (`setStatus` only) |
| Closed | Any transition | Blocked (terminal) | Closed | No guard in `setStatus()` |

## State-Dependent Actions (`Account.java`)
| State | Action (`$50` on `$100` balance) | Expected (Guidelines) | Actual (`Account.java`) | Result |
|---|---|---|---|---|
| Unverified | `deposit(50)` | `false` (balance `$100`) | `true` (balance `$150`) | Fail (Bug) |
| Unverified | `withdraw(50)` | `false` (balance `$100`) | `true` (balance `$50`) | Fail (Bug) |
| Verified | `deposit(50)` | `true` (balance `$150`) | `true` (balance `$150`) | Pass |
| Verified | `withdraw(50)` | `true` (balance `$50`) | `true` (balance `$50`) | Pass |
| Suspended | `deposit(50)` | `true` (balance `$150`) | `true` (balance `$150`) | Pass |
| Suspended | `withdraw(50)` | `false` (balance `$100`) | `false` (balance `$100`) | Pass |
| Closed | `deposit(50)` | `false` (balance `$100`) | `false` (balance `$100`) | Pass |
| Closed | `withdraw(50)` | `false` (balance `$100`) | `false` (balance `$100`) | Pass |