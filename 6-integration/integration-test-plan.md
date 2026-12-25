# Sandwich integration test plan — withdrawals

Verify that a $40 withdrawal reaches the requested account exactly once and that the customer sees a message consistent with the balance change. The middle layer is `AccountService.processWithdrawal`. It looks up the account and returns the decision from `Account.withdraw`.

## Test stages

Each row uses a fresh service. The arrows show the direction of calls. The two integration paths meet at the service and the final stage uses all three production classes.

| Stage | Call path | What to check |
| --- | --- | --- |
| Unit | JUnit driver → AccountService → account stubs | Account selection, amount, call count and returned decision |
| Top-down | ClientController → AccountService → account stub | The controller reports the stub's decision and the stub receives exactly one $40 request |
| Bottom-up | JUnit driver → AccountService → Account | The service result agrees with the real balance change |
| Combined | ClientController → AccountService → Account | The customer message and both balances agree with the request |

## Procedure and expected results

Register the accounts shown below, then request $40 from A2. Invoke the service directly for unit and bottom-up cases. For top-down and combined cases, call `handleWithdrawal("A2", 40.0)`. Real accounts start Verified unless a row specifies another status.

| Case | Setup | Expected result |
| --- | --- | --- |
| U1–U2 | Register A1 first, then A2. Configure A2 to approve or decline. | Return true or false respectively. Only A2 receives one $40 request. |
| U3 | Register only A1. | Return false. A1 receives no withdrawal request. |
| T1–T2 | Configure A2 to approve or decline. | Show the corresponding message below. A2 receives one $40 request in either case. |
| B1 | A2 holds $100. | Return true. A2 ends at $60. |
| B2 | A2 holds $30. | Return false. A2 stays at $30. |
| C1 | Register A1 with $200, then A2 with $100. | Show success. A2 ends at $60 and A1 stays at $200. |
| C2 | Register A1 with $200, then A2 with $30. | Show failure. Both balances remain unchanged. |
| C3–C5 | A2 holds $100 and is Suspended, Closed or Unverified, respectively. | Reject the withdrawal, leave $100 and preserve the status. |

## Requirements and assumptions

Sections 2 and 3 allow Verified withdrawals and block withdrawals in all three restricted states. C3–C5 use sufficient funds to isolate the status rule. The $40 request stays below the section 7 high-value threshold. This suite does not exercise credit scoring.

The tests assume withdrawals cannot overdraw the account. Section 4 explicitly gives the balance rule for transfers. A1 and A2 are internal lookup keys. The login ID format applies to the login page. Call counts, stub decisions and checking an unrelated balance are supplementary integration checks.

The following exact messages come from ClientController. The guidelines require success feedback and leave the withdrawal wording open.

- Success — `Withdrawal successful`
- Failure — `Withdrawal failed: Insufficient funds, suspended/closed account, or invalid amount`

## Running the tests

From the repository root with Java 17 and Maven, run the unit cases first and then the integration cases.

```sh
mvn -Dtest=AccountServiceTest test
mvn -Dtest=IntegrationTest test
```

All three unit cases and eight of nine integration cases passed. C5 exposed a section 3 violation. The controller reported success and the Unverified balance fell from $100 to $60. C5 carries the `known-defect` tag and runs by default. Add `-DexcludedGroups=known-defect` to omit it when running the unaffected cases. The cases are independent and do not require JUnit to execute methods in a particular order.

See the [driver and stub strategy](mock-strategy.md), [unit tests](../src/test/java/banking/AccountServiceTest.java) and [integration tests](../src/test/java/banking/IntegrationTest.java).
