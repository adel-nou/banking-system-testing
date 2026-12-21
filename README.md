# Banking System Testing

Term project: Software Testing, Validation and Verification (CSE341, CSE338, CSE225), Fall 2026, Dr. Islam El-Maddah.

## Run
    mvn test
Coverage report: `target/site/jacoco/index.html` (needs JDK 17+).

## Structure
| Path | Content |
|---|---|
| `src/main/java/bank` | Code under test |
| `src/test/java/bank` | JUnit 5 tests |
| `mutants/` | Manual mutants (M1-M6+) |
| `ui/` | GUI files and UI tests |
| `docs/` | Report deliverables |

## Account lifecycle (from the written transitions)
```mermaid
stateDiagram-v2
    [*] --> Unverified
    Unverified --> Verified: Verify
    Verified --> Suspended: Violation
    Suspended --> Verified: Appeal
    Suspended --> Closed: AdminAction
    Verified --> Closed: AdminAction
```

## Checklist (weights)
- [ ] Black-box and white-box tests (15%)
- [ ] Mutation testing (10%)
- [ ] UI testing (15%)
- [ ] State-based testing (20%)
- [ ] TDD: Client Credit Score Check (25%)
- [ ] Documentation and creativity (15%)

## Open questions for the instructor
1. The two state diagrams disagree with each other and with the written transitions. Which is correct? Is AdminAction allowed from Verified?
2. `ClientController`, `TransactionProcessor`, `AccountService` and the GUI files are listed as provided, but are not in the project PDF.
3. `withdraw` accepts zero and negative amounts (a negative one increases the balance). Intended defect?
