# Test assumptions and scope

| Decision | Reason and scope |
|---|---|
| Block transactions on Unverified accounts | The stated restriction covers deposits and withdrawals. The [black-box cases](../1-black-box/test-cases.md) extend it to sending and receiving transfers because full access requires verification. |
| Permit deposits on Suspended accounts | The description calls this state view-only but explicitly blocks only withdrawals and transfers. [Mutation case T06](../4-mutation/test-case-table.md) records the supplied behavior. State case ST-14 checks only withdrawals and transfers. |
| Allow a withdrawal up to the available balance | The [withdrawal plan](../6-integration/integration-test-plan.md) assumes no overdraft. The tests use cent increments for boundaries. |
| Treat $1,000 as a cumulative daily limit | [BUG-03](../3-ui/ui-bug-list.md#bug-03-daily-transfer-limit-is-not-enforced) checks two transfers on the same day. It does not establish when a day resets. |
| Check status before credit score | The [TDD decision table](../7-tdd/expected-behavior.md) rejects Unverified accounts and nonpositive amounts. A separate method supplies the denial message. The tests exercise this service independently of the transaction methods. |
| Distinguish client and administrator IDs | The [login cases](../1-black-box/test-cases.md) apply ACC-XXXX to clients and accept admin for administrators. Internal account lookup keys follow a separate convention. |

## Reading the evidence

The [state case table](../5-state/state-test-cases.md) reflects the current Java assertions. The older Word report describes an earlier version. The [state model note](../5-state/diagram-discrepancy-note.md) describes observed behavior, including actions that violate the expected restrictions.

The Java results come from an unfiltered Maven run. The browser results, JavaScript cases, TDD phase logs and coverage counters come from separate recorded runs. A single defect can cause failures in several suites.
