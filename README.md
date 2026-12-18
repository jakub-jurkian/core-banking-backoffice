# core-banking-backoffice

## Validation rules

The same rules apply when an account is created (`POST /api/accounts`) and when it is changed
(`PUT /api/accounts/{id}`), except where noted.

| Field             | Rule                                                                                             |
|-------------------|--------------------------------------------------------------------------------------------------|
| `ownerName`       | not blank, 2–30 characters                                                                       |
| `withdrawalLimit` | required, from `0.00` to `20000.00`, at most 2 decimal places                                    |
| `status`          | required, one of `ACTIVE`, `FROZEN`, `CLOSED`; a new account may only be `ACTIVE` or `FROZEN`    |

- The withdrawal limit is the largest amount of a single withdrawal, not a daily limit.
- `CLOSED` is not allowed on create, because closing an account is a later step in its
  lifecycle. On change any of the three values passes validation.
- Invalid data returns `400 Bad Request` with the invalid fields and their messages, and
  nothing is saved.


## Business Rules

A `CLOSED` account cannot be changed. A PUT /api/accounts/{id} on a closed account returns 409. Response is Problem Details.

Account with existing transactions cannot be deleted.