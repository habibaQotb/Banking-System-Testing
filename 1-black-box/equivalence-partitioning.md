# Equivalence Partitioning

Each input is split into classes that the system should treat the same way. One value is tested from each class. V = valid, I = invalid.

| Input | Class | V/I | Test cases |
|---|---|---|---|
| Client ID | ACC- followed by 4 digits | V | LG01, LG11 |
| Client ID | Blank or spaces only | I | LG03, LG04 |
| Client ID | Wrong number of digits | I | LG05, LG06 |
| Client ID | Wrong prefix, case or hyphen | I | LG07, LG08, LG09 |
| Client ID | Non-digit after prefix | I | LG10 |
| Password | 4-8 alphanumeric | V | LG13-LG16 |
| Password | Shorter than 4 | I | LG12 |
| Password | Longer than 8 | I | LG17 |
| Password | Has a special character or space | I | LG18, LG19 |
| Role | Client or Administrator | V | LG01, LG02 |
| Role | None selected | I | LG20 |
| Amount field | Positive number | V | AF05, AF06 |
| Amount field | Empty or non-numeric | I | AF01, AF02 |
| Amount field | Zero or negative | I | AF03, AF04 |
| Deposit amount | > 0 | V | DEP04, DEP05 |
| Deposit amount | <= 0 | I | DEP01-DEP03 |
| Deposit amount | NaN or Infinity | I | DEP09, DEP10 |
| Withdrawal amount | 0 < amount <= balance | V | WD03-WD06 |
| Withdrawal amount | <= 0 | I | WD01, WD02 |
| Withdrawal amount | > balance | I | WD07 |
| Transfer amount | 0 < amount <= balance and <= 1000 | V | TR03-TR06, TR08, TR09 |
| Transfer amount | <= 0 | I | TR01, TR02 |
| Transfer amount | > 1000 | I | TR07, TR21 |
| Transfer amount | > balance | I | TR10 |
| Daily transfer total | <= 1000 | V | TR18 |
| Daily transfer total | > 1000 | I | TR19, TR20 |
| Account status (own) | Verified | V | DEP05, WD04, TR04 |
| Account status (own) | Suspended | V for deposit, I for withdrawal/transfer | DEP06, WD08, TR11 |
| Account status (own) | Closed | I | DEP07, WD09, TR12 |
| Account status (own) | Unverified | I | DEP08, WD10, TR16 |
| Target account | Verified or Suspended | V | TR04, TR13 |
| Target account | Closed, Unverified or unknown | I | TR14, TR15, TR17 |
| Credit score | 300-599 | V (limited to 500) | CS01-CS04, CS07 |
| Credit score | 600-850 | V | CS05, CS06, CS08 |
| Credit score | < 300 | I | CS13 |
| Credit score | > 850 | I | CS14 |
| Requested amount (credit) | <= 500 | V for any score | CS01-CS03 |
| Requested amount (credit) | > 500 | Needs score >= 600 | CS04-CS08 |
| Status (credit) | Verified | V | CS01-CS08 |
| Status (credit) | Suspended or Closed | I | CS09-CS12 |
