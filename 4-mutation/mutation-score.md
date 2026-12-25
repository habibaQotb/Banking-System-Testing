### Task 4 – Mutation Score

Mutation Score = 100 × Killed / (Total − Equivalent)

Full suite (14 tests) against the 11 mutants: 11 killed, 0 survived, 0 equivalent, so the mutation score is 100 × 11 / (11 − 0) = **100 %**.

T13 and T14 were added because the first 12 tests never tried a zero or negative withdrawal. Without them, M10 and M11 survive and the score is 100 × 9 / (11 − 0) = 81.8 %.
