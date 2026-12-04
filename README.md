# Banking-Software

Revature Project 1 by Tyler Pyrzenski and Ameen Aghazadeh

A console banking application written in Java. Customers use it to manage their accounts and move money. Bank employees use it to look up customers, freeze accounts, send wire transfers and keep notes on accounts. Banking data is stored in PostgreSQL, and employee notes and activity logs are stored in MongoDB.

## Features

Customers can register, log in, update their profile, open checking and savings accounts, deposit, withdraw, transfer money to another account, view their transaction history (filtered by type and date), and close an account once its balance is 0.

Employees can log in, look up a customer by email, view a customer's accounts and transaction history, send wire transfers, freeze and unfreeze accounts, and add notes to accounts. Notes can be searched by tag or filtered by author and date, and employees can see which accounts have open suspicious-activity flags. Employee actions are saved in an activity log that can be filtered by employee, action and date.

## Technologies

Java 17, Maven, PostgreSQL with JDBC, MongoDB Java driver, jBCrypt, JUnit 5 and Mockito

## Architecture

The project is split into layers:

- ui: the console menus, which read input and print results.
- service: the business rules, for example no overdrafts and only employees can freeze accounts.
- dao: the data access interfaces, with a postgres package for the JDBC implementations and a mongo package for the MongoDB ones.
- model: Customer, Employee, Account, Transaction, AccountNote and ActivityLog.
- config: AppConfig creates the objects and connects the layers, and ConnectionFactory opens the database connections.
- exception: ValidationException, UnauthorizedException and DataAccessException.

Menus call services, services call the DAO interfaces, and only the DAO classes talk to a database.

## PostgreSQL design

The full schema is in src/main/resources/schema.sql.

| Table | Columns |
|---|---|
| customers | customer_id (PK), first_name, last_name, email (unique), password_hash, phone |
| employees | employee_id (PK), first_name, last_name, email (unique), password_hash |
| accounts | account_number (PK), account_balance (cannot go below 0), status (ACTIVE, FROZEN or CLOSED), account_type (CHECKING or SAVINGS), customer_id (FK to customers) |
| transactions | transaction_id (PK), account_id (FK to accounts), type (DEPOSIT, WITHDRAWAL, TRANSFER_IN or TRANSFER_OUT), amount, balance_after, created_at, initiated_by_employee_id (FK to employees, null when the customer made it) |

A customer can have many accounts, and an account can have many transactions. When an employee sends a wire transfer, their ID is saved on the transaction. There is an index on transactions (account_id, created_at) for loading history, and one on accounts (customer_id) for loading a customer's accounts.

## MongoDB design

The database is banking_app, with two collections. Both are created automatically the first time the app saves to them.

account_notes

```javascript
{
  _id: ObjectId("..."),
  accountId: 1,
  employeeId: 1,
  text: "Customer called about a large withdrawal",
  tags: ["customer-contact", "large-withdrawal"],
  createdAt: ISODate("2026-12-03T10:15:00Z"),
  relatedTransactionId: 12
}
```

relatedTransactionId is only saved when the note is about a specific transaction. Indexes: (accountId, createdAt) for viewing an account's notes, tags for searching by tag, and (employeeId, createdAt) for filtering by author.

activity_logs

```javascript
{
  _id: ObjectId("..."),
  employeeId: 1,
  actionType: "FREEZE_ACCOUNT",
  targetType: "ACCOUNT",
  targetId: 1,
  details: "Status set to FROZEN",
  createdAt: ISODate("2026-12-03T10:16:00Z")
}
```

actionType is one of VIEW_CUSTOMER, VIEW_ACCOUNT, WIRE_TRANSFER, FREEZE_ACCOUNT, UNFREEZE_ACCOUNT or CREATE_NOTE. Indexes: (targetType, targetId, createdAt) and (employeeId, createdAt).

## Note tags

Tags are entered as a comma-separated list. Before a note is saved, each tag is trimmed and lowercased, spaces and underscores are changed to hyphens, any character that is not a letter, number or hyphen is removed, and duplicate tags are dropped. A tag has to start with a letter, and every note needs at least one tag. For example, "Large Withdrawal" is saved as large-withdrawal.

Wire transfer notes automatically get the wire-transfer tag, and freeze and unfreeze notes get account-frozen or account-unfrozen.

Suggested tags: general, suspicious-activity, customer-request, wire-transfer, identity-verified, fraud-review, account-frozen, account-unfrozen, large-deposit, large-withdrawal, customer-contact, address-change, complaint, follow-up-required, resolved. Tags that have already been used on other notes are also shown as suggestions.

## Why the data is split between the two databases

Customers, employees, accounts and transactions are in PostgreSQL because they depend on each other through foreign keys, they need constraints like no negative balance, and money movements need transactions that either fully save or roll back.

Notes and activity logs are in MongoDB because they are mostly text with a different number of tags on each note, they are only added and searched (never updated), and they do not need joins.

## Cross-database references and consistency

MongoDB documents refer to PostgreSQL rows by ID (accountId, employeeId, targetId and relatedTransactionId). A note can only be added to an account that exists in PostgreSQL.

PostgreSQL is the source of truth for money. Deposits, withdrawals and transfers each run as one JDBC transaction, so the balance change and the transaction record are saved together or not at all.

For employee actions such as a wire transfer or freezing an account, the PostgreSQL change is committed first, and then the note and the activity log are written to MongoDB. If the MongoDB write fails, the PostgreSQL change is not undone. The employee sees a warning and can enter the note again.

## Configuration

Copy src/main/resources/application.properties.EXAMPLE to application.properties in the same folder, and fill in db.url, db.user, db.password, mongo.uri and mongo.database. application.properties is listed in .gitignore, so passwords are never committed.

## Employee accounts

Employees cannot sign up in the app. Employee accounts are created by seed.sql, which inserts them with BCrypt-hashed passwords.

Test logins created by seed.sql:

- Employee: joseph@bank.com / Employee123!
- Customer: revature@test.com / Password123!

## Setup and run

1. Install Java 17, Maven, PostgreSQL and MongoDB (local or Atlas).
2. Start PostgreSQL and MongoDB.
3. Create a PostgreSQL database named banking_app.
4. Run schema.sql and then seed.sql on banking_app. Running seed.sql again deletes all data and resets it to the demo data. For a clean start, also drop the account_notes and activity_logs collections in MongoDB.
5. Set up application.properties as described in Configuration.
6. Run Main.java.

## Tests

Run mvn test from the project folder, or run the test folder in IntelliJ. The DAOs are mocked with Mockito, so the tests do not need a database. They cover the services, tag cleanup, console input reading and password hashing.

## DAO implementation

Each DAO is an interface, such as AccountDao or AccountNoteDao, with an implementation for its database: AccountDaoPostgres uses JDBC and MongoAccountNoteDao uses the MongoDB driver. The JDBC DAOs use PreparedStatement with ? placeholders, so user input is never added directly to SQL. SQL errors are wrapped in DataAccessException so the menu can show a clear error message instead of a stack trace. Because the services only depend on the interfaces, the tests can replace the DAOs with mocks.

## Known limitations

- The app only runs in the console. There is no web interface.
- Employee accounts can only be added through seed.sql.
- If MongoDB goes down while the app is running, notes and activity logs cannot be saved, but money operations in PostgreSQL still go through.

## Optional enhancements

On startup, the app checks that it can connect to both PostgreSQL and MongoDB. If one is not reachable, it says which one and stops, instead of failing later at the first login.
