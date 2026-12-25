# Boundary Value Analysis

Errors tend to sit at the edges of a range, so each edge is tested just below, on, and just above it. Money uses a step of 0.01, scores and lengths a step of 1.

| Boundary | Below | On | Above | Test cases |
|---|---|---|---|---|
| Client ID digits = 4 | 3 (reject) | 4 (accept) | 5 (reject) | LG05, LG01, LG06 |
| Password minimum = 4 | 3 (reject) | 4 (accept) | 5 (accept) | LG12, LG13, LG14 |
| Password maximum = 8 | 7 (accept) | 8 (accept) | 9 (reject) | LG15, LG16, LG17 |
| Deposit minimum, > 0 | -0.01 (reject) | 0 (reject) | 0.01 (accept) | DEP02, DEP03, DEP04 |
| Withdrawal minimum, > 0 | -0.01 (reject) | 0 (reject) | 0.01 (accept) | WD01, WD02, WD03 |
| Withdrawal maximum = balance 500 | 499.99 (accept) | 500 (accept) | 500.01 (reject) | WD05, WD06, WD07 |
| Transfer minimum, > 0 | -0.01 (reject) | 0 (reject) | 0.01 (accept) | TR01, TR02, TR03 |
| Transfer limit = 1000 | 999.99 (accept) | 1000 (accept) | 1000.01 (reject) | TR05, TR06, TR07 |
| Transfer maximum = balance 300 | 299.99 (accept) | 300 (accept) | 300.01 (reject) | TR08, TR09, TR10 |
| Daily total = 1000 | - | 1000 (accept) | 1000.01 (reject) | TR18, TR19 |
| Credit amount threshold = 500, score 599 | 499.99 (approve) | 500 (approve) | 500.01 (reject) | CS02, CS03, CS04 |
| Credit score threshold = 600, high value | 599 (reject) | 600 (approve) | 601 (approve) | CS04, CS05, CS06 |
| Credit score minimum = 300 | 299 (exception) | 300 (valid) | - | CS13, CS01 |
| Credit score maximum = 850 | - | 850 (valid) | 851 (exception) | CS08, CS14 |
