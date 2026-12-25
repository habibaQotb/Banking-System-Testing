# Expected Behavior: Client Credit Score Check

Before a high-value withdrawal, transfer or loan, the system checks the client's credit score and approves or rejects the transaction.

## Inputs
| Input | Type | Meaning |
|---|---|---|
| `creditScore` | int | The client's credit score, 300 to 850 |
| `amount` | double | The requested amount in dollars |
| `accountStatus` | String | The current account status |

## Rules
`isTransactionApproved` checks these in order:

1. **Account status:** if the account is Closed or Suspended, return `false`, whatever the score is.
2. **Score range:** if the score is below 300 or above 850, throw `IllegalArgumentException`.
3. **Score threshold:**
   - $500.00 or less: approved for any valid score.
   - More than $500.00: approved if the score is 600 or more, otherwise rejected.
4. **Amount:** if the amount is 0 or less, return `false`.

## Decision Table
| Status | Score | Amount | Result |
|---|---|---|---|
| Closed, Suspended or Unverified | Any | Any | `false` |
| Verified | Below 300 or above 850 | Any | `IllegalArgumentException` |
| Verified | 300-850 | 0 or less | `false` |
| Verified | 300-850 | Above 0, up to $500 | `true` |
| Verified | 300-599 | Above $500 | `false`, with the denial message |
| Verified | 600-850 | Above $500 | `true` |

## Messages
| Case | Text |
|---|---|
| Invalid score | `Invalid credit score. Score must be between 300 and 850.` |
| Low score on a high-value amount | `Transaction denied: Credit score below 600 threshold for high-value requests.` |

`getDenialMessage` returns the second message. It returns empty text when the low score is not the reason for the rejection.

## Assumptions
The project description does not cover these points, so we decided them:

1. **Unverified accounts return `false`.** Section 7 does not list them, but section 3 allows them no deposits or withdrawals.
2. **Amounts of 0 or less return `false`.** Section 4 has this rule for transfers, so we applied it to every transaction.
3. **The denial message has its own method.** The description asks for both `false` and a message, and a boolean cannot hold text.