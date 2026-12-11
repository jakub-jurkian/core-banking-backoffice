# Core Banking Back-Office: Account Management (Spring Boot)

> Working draft. **[ME]** = my own proposal, **[AI]** = suggestion to consider. Technical details
> (fields, types, endpoints) are deliberately left out and will be decided separately.
>
> Same domain as my FD2 (Angular) project, but a separate and much smaller application: one main
> entity (account) and one child entity (transaction). Extra entities, libraries or JavaScript earn
> no points here and only add code I may have to change at the defense.

## 1. Concept [ME]

An internal back-office application for bank employees, not a customer banking app. It is the
bank's central register of accounts and transactions, which is the source of truth for:

- who owns which account,
- how much money is on it,
- which deposits and withdrawals changed the balance.

Employees use it for everyday account handling and exceptions: customer calls, fraud alerts,
corrections and closing accounts. It offers a REST API and a simple Thymeleaf panel, both built on
the same service layer.

## 2. Users and roles

- **[ME]** Only bank employees log in. Customers are data and never log in.
- **[ME]** **Operator:** browses, opens and edits accounts, posts deposits and withdrawals.
- **[ME]** **Admin:** everything an operator can do, plus freezing, unfreezing, closing and
  deleting accounts.
- **[AI]** The roles must work the same way in the API and in the panel: a missing permission
  gives 403, and a request without login gives 401.
- **[AI]** Employee management, suspended employees and the profile view stay in FD2 only.

## 3. Domain objects

- **[ME]** **Account** (main entity) and **transaction** (child entity, belongs to one account).
- **[AI]** The course fixes the account's shape: one text property with a minimum length, one
  number with a range and one status with 3–4 values. Text: the owner's name. Number: the
  **withdrawal limit**, the largest amount of a single withdrawal (not a daily limit). Status:
  active, frozen, closed.
- **[AI]** **Status lifecycle.** A new account is always active. Active and frozen switch both
  ways; either can be closed, but only at a zero balance. Closed is final.
- **[AI]** Keep the owner as a property of the account, not a separate customer entity. A
  customer entity earns no points here.
- **[AI]** The balance is **stored** on the account and changed only by posting a transaction,
  never edited directly. FD2 computes it, but here one operation must change two tables in one
  transaction, and posting a transaction is that operation.
- **[AI]** A transaction's free-text field is called **title**, the same as in FD2.
- **[AI]** **Audit log**: who tried to do what to which account, and whether it worked. It must
  survive a rolled-back operation, so rejected attempts stay visible. It is not tied to the
  account by a foreign key, so deleting an account does not break or erase its audit history.
- **[AI]** **Rejected postings differ from FD2.** FD2 keeps a rejected transaction as a row with a
  reason. Here a rejected posting is rolled back and leaves no transaction; only the audit entry
  remains.
- **[AI]** **Documents**: files attached to an account, e.g. a signed agreement or an ID scan.
- **[AI]** **Employees** as database users with roles, for logging in.

## 4. Typical situations [ME]

- **"Where did my money go?"** A customer calls support. The operator opens the account and reads
  its transaction history.
- **Cash at the counter.** The operator posts a deposit or withdrawal. A frozen account, a
  withdrawal above the account's limit or insufficient funds produces a clear error.
- **Fraud alert.** An admin freezes the account. From then on, postings fail until it's unfrozen.
- **Customer leaves the bank.** The balance is paid out (a withdrawal down to 0), then an admin
  closes the account.
- **Opened by mistake.** An admin deletes the account. This works only while it has no
  transactions; an account with history is closed instead, never deleted.

### [AI] Additions to the situations

- **Failed attempts.** A rejected posting changes nothing on the account, but the attempt is still
  in the audit log.
- **Closed account.** Read-only, no postings, still visible in lists. It cannot be reopened.
- **Closing rule.** Closing is allowed only at a zero balance. Otherwise the server refuses with a
  clear error.
- **Operator tries to change the status.** An operator may edit an account, but changing its
  status is refused; only an admin can freeze, unfreeze or close.
- **Two operators at once.** Two employees edit the same account at the same time; the second save
  must not silently overwrite the first.
- **Paperwork.** An operator attaches a customer document to the account and downloads it later.
  Wrong file types or files that are too large are refused with a message on the same page.
- **Report for a manager.** The account list is exported to a CSV file. Owner names such as
  `Kowalski, Jan` or `"Alfa" Sp. z o.o.` test commas and quotes.

## 5. What the application offers

- **[ME]** Account list with balance and opening date.
- **[ME]** All-transactions list.
- **[AI]** The account list is paged and filtered by status (e.g. "all frozen accounts"); paging
  and filtering happen in the database.
- **[AI]** The all-transactions list shows whose account each transaction belongs to.
- **[AI]** Account page: account data, its transactions and its documents with an upload form.
- **[AI]** Panel views: login, account list, add-account form, account page. Nothing more.
- **[AI]** REST API with the same operations, documented in OpenAPI.

## 6. Technology

- **[ME]** Spring Boot 4.1, Java 21, Gradle (Groovy DSL), PostgreSQL from `compose.yaml`,
  Thymeleaf. All fixed by the course.
- **[AI]** Things to keep in mind:
  - **Business rules on the server.** Insufficient funds, a withdrawal above the limit, posting
    to a frozen or closed account, closing only at a zero balance, deleting only without
    transactions and status changes by admins only are enforced by the service layer, not only
    hidden in the panel.
  - **Filtering in the database.** Unlike FD2, paging and filtering must run in SQL, not in
    memory.
  - **No extra libraries.** Only what a requirement needs (springdoc, Spring Security,
    Testcontainers).
  - **Errors in one place.** All API errors come back as Problem Details from one handler.

## 7. Data and privacy

- All seed data is synthetic: made-up names, generated account numbers, `@bank.test` emails.
- Generate enough of it (accounts in every status, transactions) to make paging and filtering
  meaningful, plus one employee per role. Seed data obeys the rules: closed accounts have a zero
  balance, and each balance equals the sum of its account's transactions.
- Money is handled as an exact decimal, never a floating-point number. (FD2 stores whole grosze
  because its backend has no decimal type; Java has an exact decimal type, so that is not needed
  here.)

## 8. Open questions

- [x] Is an admin a superset of an operator? - yes (same as FD2)
- [x] Who unfreezes accounts? - admin (same as FD2)
- [x] One currency or several? - one (same as FD2)
- [x] Is the balance stored or computed here? - stored
- [x] Do account types (personal, business) carry over from FD2, or stay out? - stay out: no
      requirement awards points for them, and a fourth client-set field would break "all three
      fields" of R1.4 and add code to change at the defense
- [x] Which business rule is the one refused with 409 and described in the README? - no postings
      to a frozen or closed account
- [x] Which operation changes two tables in one transaction, and what can fail after the first
      write? - posting a transaction: the transaction is saved, then the balance is updated;
      insufficient funds is detected after the save and the whole operation rolls back
- [x] What exactly goes into the audit log, and when? - every posting attempt (account, type,
      amount, result), written in its own transaction so failed attempts survive the rollback
- [x] Is deleting an account allowed only without transactions, or always? - only without
      transactions; an account with history is closed instead
- [x] Which document types and what maximum size are allowed? - PDF, JPG and PNG, up to 5 MB
- [x] Who may change an account's status? - admin only, in the API and in the panel; an operator's
      change is refused with 403
