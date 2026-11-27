# Expected Behavior: Client Credit Score Check

Assumptions:
score range 300-850, tier thresholds 500 and 650, limits 0 / 1000 / 10000.

| Score | Eligibility | canTransfer | Transfer limit |
|---|---|---|---|
| < 300 or > 850 | n/a | IllegalArgumentException | IllegalArgumentException |
| 300-499 | DENIED | false | 0 |
| 500-649 | LIMITED | true | 1000 |
| 650-850 | FULL | true | 10000 |

Rules:
1. Every method validates the score first; invalid input always throws `IllegalArgumentException`.
2. `canTransfer` is true for every tier except DENIED.
3. The limit depends only on the tier.