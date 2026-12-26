# Mutants

One folder per mutant, each holding a full copy of `Account.java` (package `bank`) with exactly one change.

| IDs | Target |
|---|---|
| M1-M6 | The project's suggested mutants (deposit boundary, deposit status, deposit calculation, withdraw boundary, withdraw status, withdraw calculation) |
| M7-M9 | Extra mutants on the `amount <= 0` guard and the Closed check in `withdraw()` |
| M10 | Swapped guard order in `withdraw()` (equivalent) |
| T1-T7 | Mutants of `transfer()` (T7 is equivalent) |

Run them all: `run-mutants.ps1` (PowerShell) or `run-mutants.sh` (bash). Both copy each mutant over `src/main/java/bank/Account.java`, run `AccountTest` and `AccountTransferTest`, then restore the original.Results and justification: Section 7 of the final report.
