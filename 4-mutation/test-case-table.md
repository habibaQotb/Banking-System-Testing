# Task 1: JUnit Test Cases

## Overview

A JUnit 5 test suite was developed to test the `Account` class, focusing on the `deposit()` and `withdraw()` methods.

The test suite contains 14 test cases covering valid operations, invalid inputs, account status restrictions, and balance boundary conditions.

## Test Cases

| Test ID | Test Case                         | Initial Balance | Status    | Input Amount | Expected Result                                            | Actual Result             |
| ------- | --------------------------------- | --------------- | --------- | ------------ | ---------------------------------------------------------- | ------------------------- |
| T01     | Valid Deposit                     | 100             | Verified  | 50           | Success, balance = 150                                     | Success, balance = 150    |
| T02     | Zero Deposit                      | 100             | Verified  | 0            | Rejected, balance = 100                                    | Rejected, balance = 100   |
| T03     | Negative Deposit                  | 100             | Verified  | -100         | Rejected, balance = 100                                    | Rejected, balance = 100   |
| T04     | Deposit to Closed Account         | 100             | Closed    | 50           | Rejected, balance = 100                                    | Rejected, balance = 100   |
| T05     | Smallest Positive Deposit         | 100             | Verified  | 0.01         | Success, balance = 100.01                                  | Success, balance = 100.01 |
| T06     | Deposit to Suspended Account      | 100             | Suspended | 50           | Success according to current implementation, balance = 150 | Success, balance = 150    |
| T07     | Valid Withdrawal                  | 100             | Verified  | 40           | Success, balance = 60                                      | Success, balance = 60     |
| T08     | Withdrawal Exceeding Balance      | 100             | Verified  | 100.01       | Rejected, balance = 100                                    | Rejected, balance = 100   |
| T09     | Withdrawal Equal to Balance       | 100             | Verified  | 100          | Success, balance = 0                                       | Success, balance = 0      |
| T10     | Withdrawal from Suspended Account | 100             | Suspended | 40           | Rejected, balance = 100                                    | Rejected, balance = 100   |
| T11     | Withdrawal from Closed Account    | 100             | Closed    | 40           | Rejected, balance = 100                                    | Rejected, balance = 100   |
| T12     | Withdrawal Just Below Balance     | 100             | Verified  | 99.99        | Success, balance = 0.01                                    | Success, balance = 0.01   |
| T13     | Zero Withdrawal                   | 100             | Verified  | 0            | Rejected, balance = 100                                    | Rejected, balance = 100   |
| T14     | Negative Withdrawal               | 100             | Verified  | -50          | Rejected, balance = 100                                    | Rejected, balance = 100   |

## Execution Result

All 14 test cases passed successfully when executed against the original `Account` implementation.
