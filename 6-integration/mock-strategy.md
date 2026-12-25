# Withdrawal drivers and stubs

## Driver above AccountService

In the unit tests and in `bottomUpServiceDriverChecksRealAccount`, the JUnit method takes the controller's place. It registers accounts, calls `processWithdrawal("A2", 40.0)` and checks the boolean result. This lets the bottom-up test check the real account balance independently of the controller's message formatting.

## Stub below AccountService

[WithdrawalAccountStub](../src/test/java/banking/WithdrawalAccountStub.java) extends `Account` so the service can register it through `addAccount` and use the real account number for lookup. Its overridden `withdraw` records each amount and returns a preset decision. The recorded list must equal `[40.0]` for the target and remain empty for any other account.

The stub ignores its opening balance. An approval with a zero balance is deliberate. It checks whether the service passes the decision through unchanged. Only the real-account cases verify sufficient funds and balance updates.

## Removing the doubles

The top-down tests replace the driver with `ClientController` while retaining the stub. The bottom-up tests keep the driver and replace the stub with a real `Account`. The combined tests remove both doubles and register A1 before A2 to expose any accidental debit of the first account.

See the [test plan](integration-test-plan.md) for inputs, expected messages and commands.
