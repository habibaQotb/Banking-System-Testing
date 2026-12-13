# State Model Note

## What we tested

The `Account` class: its status (Unverified, Verified, Suspended, Closed) must change only in the ways the TA guidelines allow, and each status must allow only the right operations.

## Rules of the model

- Register creates a new account as Unverified.
- AdminVerify moves Unverified to Verified. AdminReject moves Unverified to Closed.
- Violation moves Verified to Suspended.
- AdminClose moves Verified or Suspended to Closed.
- Appeal moves Suspended to Verified.
- Closed is final: nothing works on a Closed account.

Any other event is rejected: the method returns `false` and the status does not change. The KYC check and the appeal fee are not part of `Account`, so they are not tested here.

## What we added

The given `Account` class only had `deposit()`, `withdraw()`, `getBalance()` and `setStatus()`. We added `adminVerify()`, `adminReject()`, `violation()`, `adminClose()`, `appeal()`, `transfer()` and `getStatus()`. `deposit()` and `withdraw()` are unchanged.

## Problems in the given code (reported, not changed)

1. The guidelines say an Unverified account permits no deposits or withdrawals, but `deposit()` and `withdraw()` allow both.
2. The guidelines call Suspended "view-only" but only lock withdrawals and transfers. `deposit()` allows deposits on a Suspended account, and the guidelines do not say whether that is correct.
3. `setStatus()` is public and changes the status without checking transitions.
