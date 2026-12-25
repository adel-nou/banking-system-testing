# TDD Summary — Client Credit Score Check (Section E)

## Test plan

The feature is implemented as `bank.CreditScoreChecker.check(creditScore, amount, accountStatus)`,
returning `true` for approved and `false` for denied. It was built test-first in five
RED–GREEN cycles plus a final refactor, one behavior per cycle, following the TDD lecture:
each test was written before the production code, made to fail for the right reason
(assertion failure, not a compile error, using a skeleton first), then passed with the
minimum code. Tests live in `CreditScoreCheckerTest` (15 tests: 6 focused tests and one
parameterized boundary table with 9 rows).

## Expected behavior

| Case | Result |
| --- | --- |
| Account status is Suspended or Closed | `false`, regardless of score or amount |
| Credit score below 300 or above 850 | throws `IllegalArgumentException`: "Invalid credit score. Score must be between 300 and 850." |
| Amount <= $500.00, any valid score, Verified account | `true` |
| Amount > $500.00 and credit score >= 600 | `true` |
| Amount > $500.00 and credit score < 600 | `false` (denial reason: "Transaction denied: Credit score below 600 threshold for high-value requests.") |
| Amount <= $0 | `false` |

Decisions for cases the guidelines do not specify: only `Verified` accounts can be
approved (so `Unverified` is also denied, matching the account state matrix); account
status is checked before score validation, so a Suspended/Closed account returns `false`
even if the score is also out of range ("rejected immediately, regardless of credit
score"); zero or negative amounts are denied.

## Red / green / refactor log

1. **Approved case** — RED: test `check(650, 600, "Verified")` expected `true`, skeleton
   returned `false` (1 failed). GREEN: minimum code `return true` (1 passed).
2. **Low score, high amount** — RED: `check(550, 600, "Verified")` expected `false`, got
   `true` (1 failed, 1 passed). GREEN: added the threshold rule
   `amount > 500 && creditScore < 600` returns `false` (2 passed).
3. **Suspended/Closed** — RED: excellent score (800) and small amount ($100) were still
   approved for Suspended and Closed accounts (2 failed, 2 passed). GREEN: added the
   status guard `!"Verified".equals(accountStatus)` as the first check (4 passed).
4. **Invalid credit score** — RED: scores 299 and 851 threw nothing
   ("Expected IllegalArgumentException to be thrown, but nothing was thrown";
   2 failed, 4 passed). GREEN: added the range check throwing
   `IllegalArgumentException` with the exact required message (6 passed).
5. **Boundary table** — parameterized `@CsvSource` test covering below/at/above each
   threshold ($499.99/$500.00/$500.01 and score 599/600, plus score limits 300/850).
   RED: all boundary rows passed, but zero and negative amounts were approved
   (2 failed, 13 passed, 15 total). GREEN: added the `amount <= 0` guard (15 passed).
6. **Refactor** — replaced magic numbers with named constants
   (`MIN_CREDIT_SCORE`, `MAX_CREDIT_SCORE`, `HIGH_VALUE_SCORE_THRESHOLD`,
   `HIGH_VALUE_LIMIT`). All 15 tests still pass, proving behavior did not change.

## Key learning points

- Test order follows what breaks the current simplest implementation, not the order of
  the rules in the specification: a denial test first would have passed for free against
  the deny-everything skeleton and proved nothing. The code order is different — status
  is checked first because the guidelines say Suspended/Closed are rejected immediately.
- RED must fail for the right reason. A skeleton placeholder turns the first failure into
  an assertion failure (`Expected: true, Actual: false`) instead of a compile error.
- Returning `false` and throwing an exception mean different things: `false` is a valid
  request that was denied, while an out-of-range score is invalid input that should
  never reach the decision logic.
- Boundary values are where off-by-one bugs live: $500.00 is approved for a 599 score
  but $500.01 is denied, so the parameterized table tests just below, exactly at, and
  just above every threshold.
- The test suite is a safety net for refactoring: changing working code (magic numbers
  to named constants) is safe because any behavior change turns a test red immediately.