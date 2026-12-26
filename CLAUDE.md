# Commands

- Requires JDK 25 (`JAVA_HOME` must point to it).
- Full check, the only definition of "done": `mvn -B -ntp verify`
- One test class: `mvn -B -ntp -pl character-creation -Dtest=TestThatDefiningRaceShould test`
- Run: `java -jar bootstrap/target/bootstrap-0.0.1-SNAPSHOT.jar`. It creates `supra.db` in the current directory, and the batch import runs 2 seconds after startup. Requests to replay are in `facade-rest/http/example.http`.

# Vocabulary

- Say "Ports & Adapters", never "Hexagonal Architecture", except inside a quotation.
- Say "application", never "domain", "service layer" or "core".
- "Supra" is the product. `character-creation` (JPMS module `be.charleshornick.supra.chargen`) is the application.

# Decisions the code does not explain

- Primary ports are concrete `final` classes, on purpose: do not extract interfaces from them. Secondary ports are functional interfaces named `ForDoingSomething`, placed next to the use case that needs them.
- Packages are organized by action, then vocabulary (`define/race`, `retrieve/race`). Two packages with the same noun are not duplication.
- No exception crosses a port. A business failure is a `Result.failure` carrying a `SupraCause`. Exceptions stay inside the secondary adapter that triggers them.
- The application decides what is valid. An adapter only rejects what cannot be read (malformed body, unknown enum value).
- Only `bootstrap` knows which adapters are combined, so transactions are decided there. Never use `@Transactional`, and never add a `TransactionManager` port.
- Each primary adapter owns its commands. `facade-batch` never reuses those of `facade-rest`.
- The application's `module-info.java` contains no `exports ... to` and no `opens`.

# Where the code is misleading

- A green build does not prove that a rule is covered. Many tests only check that there was no success; new tests must assert the exact cause of the failure.
- `Result.all(...)` wraps failures in a composite cause, even when there is only one. Code that matches on `SupraCause` must unwrap it first.
- Some fakes filter their input (`ForLoadingSnapshot` with `isBlank`). Do not copy this: a fake describes a state, never a rule.
- `Cause` is not sealed, so a `switch` on it needs a `default` and the compiler will not report a missing case.

# Tests

- Test through the primary port, with lambdas as fakes. No Mockito.
- Do not test handlers or read-only use cases that only delegate.

# Workflow

- Bug fix: first commit a test that fails for the expected reason, then commit the fix separately. The history is quoted in the articles.
- Work on `claude/*` branches and open a pull request to the `article/*` branch. Never merge it, and never squash commits.
- If a rule here conflicts with the request, say so before writing code.
