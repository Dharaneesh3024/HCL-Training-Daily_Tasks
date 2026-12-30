# Assignment 10 - SOLID and Design Patterns

Source is in src/com/dharan/solid. Class diagram: docs/class-diagram.png. Program output: docs/output.txt.

## 1. Single Responsibility violation and refactor

legacy/UserRegistrationService does four jobs in one method: it validates input, hashes the password, writes to the database through JDBC and sends the welcome mail over a raw SMTP socket. It has four reasons to change (validation rules, hashing algorithm, database, mail provider), it cannot be tested without a database and a mail server, and a change to one part risks the others.

After the refactor each job has its own class:

| Responsibility | Class |
|----------------|-------|
| Validation | validation.UserValidator |
| Persistence | repository.UserRepository, InMemoryUserRepository |
| Password hashing | security.PasswordHasher and its implementations |
| Email | notification.EmailSender, MailClientAdapter |
| Orchestration only | service.UserRegistrationService |

## 2. Strategy

PasswordHasher is the strategy interface. Sha256PasswordHasher and Pbkdf2PasswordHasher are interchangeable algorithms. The service calls hasher.hash(password) and does not know which one it has. App runs the same registration with both.

## 3. Constructor injection and Dependency Inversion

UserRegistrationService receives UserValidator, UserRepository, PasswordHasher and EmailSender through its constructor. Apart from the validator, which is a plain rule holder, it depends on interfaces only. A real database repository or a different mail provider can be passed in without touching the service, and tests can pass fakes. App is the place where the concrete objects are chosen and wired.

## 4. Patterns, each with a real need

| Pattern | Use case in this project | Where |
|---------|--------------------------|-------|
| Factory | The hasher is picked by a name from configuration (sha256 or pbkdf2). The factory keeps the choice in one place so callers do not use new on concrete classes. | PasswordHasherFactory |
| Adapter | The mail library has its own method and a Map based envelope. The adapter makes it look like EmailSender, so our code never depends on the vendor API and a vendor change touches one class. | MailClientAdapter |
| Repository | The service needs to save and find users without knowing whether the data is in MySQL, a file or memory. | UserRepository |
| Builder | User has two required and three optional fields. A builder avoids a constructor with many nullable parameters and keeps the object immutable. | User.Builder |

## 5. Why a pattern without a real need hurts

A pattern is a trade: it adds classes, indirection and vocabulary in return for flexibility in one direction. If that direction of change never happens, the cost is paid and nothing is gained. A factory with one product, an interface with one implementation that will never have another, or a builder for a three field object makes a reader jump through several files to find simple logic, makes debugging and stack traces longer, and gives new team members more to learn. It also guesses the future, and the guess is often wrong, so the abstraction ends up in the wrong place and has to be reworked anyway. The rule used here: introduce a pattern when there is a present second implementation, a present external dependency to isolate or a present construction problem, and keep the plain code otherwise. UserValidator, for example, is a plain class and has no interface because there is only one set of rules.
