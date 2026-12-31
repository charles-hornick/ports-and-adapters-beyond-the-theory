# This branch is a demonstration

- It shows what happens to a transaction when commands are nested, or chained by an event. In `TestThatSendingSeveralCommandsShould`, a handler calls the bus on purpose. Do not fix this.
- Everywhere else, the rules below apply.
- The demonstration lives in the tests of `bootstrap`. Do not move it to the production code, and do not merge this branch into another article. Fixes come from `article/5-composition-root`.

# Commands

- Requires JDK 25 (`JAVA_HOME` must point to it).
- Full check, the only definition of "done": `mvn -B -ntp verify`
- One test class: `mvn -B -ntp -pl character-creation -Dtest=TestThatDefiningRaceShould test`
- Run: `java -jar bootstrap/target/character-creation.jar`. It creates `supra.db` in the current directory. Requests to replay are in `facade-rest/http/example.http`.
- Run with the batch import, 2 seconds after startup: add `--spring.profiles.active=sqlite,batch`.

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
- A command is an atomic unit: its handler never calls the bus. A nested command would join the transaction of the outer one, and one failure would cancel everything, even what already returned a success. A sequence of commands belongs to the primary adapter, as in `CharacterImportScheduler`.
- Each primary adapter owns its commands. `facade-batch` never reuses those of `facade-rest`.
- The 12 creation points are a starting capital, not a spending limit. The balance can be negative during the creation: it is checked once, when the character is completed (not implemented yet). Do not add a guard per choice.
- The characteristics that a profession requires are not checked during the creation either: points can be invested later, and a talent can waive them.
- Between a race and a profession that exclude each other, the last choice wins and removes the other. This is not an error.
- The application's `module-info.java` contains no `exports ... to` and no `opens`.

# Where the code is misleading

- A green build does not prove that a rule is covered. After writing a test, break the rule it protects and check that it turns red.
- `Result.all(...)` wraps failures in a composite cause, even when there is only one. Unwrap it with `cause.stream()` before matching on `SupraCause`.
- `Cause` is not sealed, so a `switch` on it needs a `default` that hides missing cases. Match on `SupraCause`, which is sealed, without a `default`.

# Tests

- Test through the primary port, with lambdas as fakes. No Mockito. A fake describes a state, never a rule.
- Check results with `ResultAssertion`, never with `onSuccess` or `onFailure` callbacks: a missing branch would pass silently. `assertFailureCause` expects exactly one cause; use `assertFailureContaining` when several are expected.
- A fixture throws on a name it does not manage. Never return `undefined()` by default.
- Do not test handlers or read-only use cases that only delegate.

# Workflow

- Bug fix: first commit a test that fails for the expected reason, then commit the fix separately. The history is quoted in the articles.
- Work on `claude/*` branches and open a pull request to the `article/*` branch. Never merge it, and never squash commits.
- If a rule here conflicts with the request, say so before writing code.
