# core-banking-backoffice

## Validation rules

The same rules apply when an account is created (`POST /api/accounts`) and when it is changed
(`PUT /api/accounts/{id}`), except where noted.

| Field             | Rule                                                                                             |
|-------------------|--------------------------------------------------------------------------------------------------|
| `ownerName`       | not blank, 2–30 characters                                                                       |
| `withdrawalLimit` | required, from `0.00` to `20000.00`, at most 2 decimal places                                    |
| `status`          | required, one of `ACTIVE`, `FROZEN`, `CLOSED`; a new account may only be `ACTIVE` or `FROZEN`    |
| `version`         | required on change only; the value last read with `GET /api/accounts/{id}`                       |

- The withdrawal limit is the largest amount of a single withdrawal, not a daily limit.
- `CLOSED` is not allowed on create, because closing an account is a later step in its
  lifecycle. On change any of the three values passes validation.
- Invalid data returns `400 Bad Request` with the invalid fields and their messages, and
  nothing is saved.


## Business Rules

A `CLOSED` account cannot be changed. A PUT /api/accounts/{id} on a closed account returns 409. Response is Problem Details.

Account with existing transactions cannot be deleted.

An account cannot be changed based on outdated data. `GET /api/accounts/{id}` returns the account's
`version`, and `PUT /api/accounts/{id}` must send it back. If the account has changed since it was
read (also by a deposit or a withdrawal), the versions differ, the PUT returns 409 as Problem
Details and nothing is saved. The client has to read the account again and repeat the change.

## One operation, two tables

`POST /api/accounts/{accountId}/transactions` posts a deposit or a withdrawal. It changes two
tables in one database transaction (`@Transactional` on `TransactionService.addTransaction`):

1. `transactions`: a new row is inserted.
2. `account`: `balance` is increased by a deposit or decreased by a withdrawal.

Either both changes are saved or neither is. If anything fails, also after the first write, the
whole operation is rolled back.

| Situation                                                  | Response          | Saved              |
|------------------------------------------------------------|-------------------|--------------------|
| Correct deposit or withdrawal                              | `201 Created`     | both changes       |
| Invalid data, e.g. an amount that is zero or negative      | `400 Bad Request` | nothing            |
| The account does not exist                                 | `404 Not Found`   | nothing            |
| Withdrawal greater than the balance                        | `409 Conflict`    | nothing            |
| Another request changed the same account at the same time  | `409 Conflict`    | nothing            |

- Invalid data is rejected by validation before the database transaction starts.
- The last case is detected by the account's `@Version` field. The `transactions` row is already
  inserted when the balance update fails, so the rollback removes it. Without this check, one
  of the two balance changes could be lost.
- All errors are returned as Problem Details.
