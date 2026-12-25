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

Register the accounts shown below, then request $40 from A2. Invoke the service directly for unit and bottom-up cases. For top-down and combined cases, call `handleWithdrawal("A2", 40.0)`. All real accounts start verified.

| Case | Setup | Expected result |
| --- | --- | --- |
| U1–U2 | Register A1 first, then A2. Configure A2 to approve or decline. | Return true or false respectively. Only A2 receives one $40 request. |
| U3 | Register only A1. | Return false. A1 receives no withdrawal request. |
| T1–T2 | Configure A2 to approve or decline. | Show the corresponding message below. A2 receives one $40 request in either case. |
| B1 | A2 holds $100. | Return true. A2 ends at $60. |
| B2 | A2 holds $30. | Return false. A2 stays at $30. |
| C1 | Register A1 with $200, then A2 with $100. | Show success. A2 ends at $60 and A1 stays at $200. |
| C2 | Register A1 with $200, then A2 with $30. | Show failure. Both balances remain unchanged. |

The controller must return these exact messages.

- Success — `Withdrawal successful`
- Failure — `Withdrawal failed: Insufficient funds, suspended/closed account, or invalid amount`

## Running the tests

From the repository root with Java 17 and Maven, run the unit cases first and then the integration cases.

```sh
mvn -Dtest=AccountServiceTest test
mvn -Dtest=IntegrationTest test
```

All three unit cases and six integration cases must pass. The cases are independent and do not require JUnit to execute methods in a particular order.

See the [driver and stub strategy](mock-strategy.md), [unit tests](../src/test/java/banking/AccountServiceTest.java) and [integration tests](../src/test/java/banking/IntegrationTest.java).
