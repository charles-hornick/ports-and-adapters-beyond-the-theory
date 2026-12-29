# Article 4: No exceptions, only `Result`

> Part of the **"Ports & Adapters: Beyond the Theory"** series.
> Previous: [Article 3, Isolating the Application with JPMS](https://dev.to/charleshornick/ports-adapters-beyond-the-theory-isolating-the-application-with-jpms-2gda)

## What this article explores

An exception chooses who catches it. With a single primary adapter, nobody notices. With two, a REST facade protected by a `@RestControllerAdvice` and a scheduled batch that is not, the same duplicate name gives a clean `409` on one side and stops the import halfway on the other.

On this branch, no exception crosses a port. A business failure is a value, `Result<T>`, and each primary adapter translates it in its own way.

The problem itself can be reproduced on [`article/4-exception-counter-example`](https://github.com/charles-hornick/ports-and-adapters-beyond-the-theory/tree/article/4-exception-counter-example).

## Run

Requires JDK 25.

```bash
mvn verify
java -jar bootstrap/target/character-creation.jar --spring.profiles.active=sqlite,batch
```

Two seconds after startup, the batch imports six names. The fourth one is a duplicate:

```
INFO  imported character 'Zaela'
INFO  imported character 'Elandra'
INFO  imported character 'Thusk'
WARN  skipped character 'Zaela': character.name.already.exists
INFO  imported character 'Mirelle'
INFO  imported character 'Kazadin'
INFO  import finished: 5/6 characters created
```

The same duplicate through REST gives a `409`:

```bash
curl -i -X POST localhost:8080/characters -H 'Content-Type: application/json' -d '{"characterName":"Zaela"}'
```

Without the option, only the REST facade starts. More requests to replay are in [`facade-rest/http/example.http`](facade-rest/http/example.http).

The data is stored in `supra.db`, in the current directory. Delete the file to start over. If it comes from an older version of this branch, delete it too: the schema has changed.

## Modules

| Module | Role |
|---|---|
| `character-creation` | The application. Depends on Pragmatica only, no framework |
| `facade-rest` | Primary adapter: HTTP |
| `facade-batch` | Primary adapter: scheduled import |
| `storage-sqlite` | Secondary adapter: characters and their snapshots |
| `compendium-json` | Secondary adapter: races and professions |
| `cqs-core` | `Bus`, commands, queries and their handlers. No Spring |
| `cqs-spring` | The Spring implementation of the bus, and the transactional decorators |
| `bootstrap` | Composition root: the only module that knows which adapters are combined |

`character-creation` was called `supra` in the previous articles. Supra is now the name of the product only.

## How a failure travels

1. **It starts with a type.** `SupraCause` is a sealed interface with five categories. They describe a meaning, never an HTTP status.
2. **The secondary adapter stops the exceptions.** `SnapshotStorage` turns a constraint violation into a `Conflict`, and an unavailable database into a `Technical`.
3. **The application qualifies.** An empty `Option` from the storage becomes a `NotFound` in the use case.
4. **Each primary adapter translates.** The REST facade answers with a status, the batch logs a line and goes on.

| `SupraCause` | REST | Example |
|---|---|---|
| `NotFound` | 404 | the character does not exist |
| `InvalidInput` | 400 | blank name, unknown race |
| `Conflict` | 409 | the name is already taken |
| `RuleViolation` | 422 | adding a point before choosing a race |
| `Technical` | 500 | database unavailable or inconsistent |

When several causes are reported together, a `Technical` hides the others. Otherwise the status follows the order of this table, and every message is returned.

## Where to look

| File | What it shows |
|---|---|
| `CreateCharacter` | a port whose signature says that it can fail |
| `SupraCause` | the categories of failure |
| `SnapshotStorage` | where exceptions are born, and where they stop |
| `ResultResponseMapper` | a `switch` without `default`, checked by the compiler |
| `CharacterImportScheduler` | the batch, with its own way to handle a failure |
| `TransactionalCommandDecorator` | a rollback decided by a `Result`, without an exception |

## Key decisions

- **The application validates, the adapters read.** An adapter only rejects what cannot be read: a malformed body or an unknown race name. Everything else is decided by the application.
- **Each primary adapter owns its commands.** The ones of the batch look like the ones of the REST facade, and they are still separate.
- **No `@Transactional`.** Whether a transaction is needed depends on the storage, and only `bootstrap` knows which one is plugged in.
- **The module of the application stays closed.** No `opens`, and no `exports ... to`.

## Series overview

| # | Article | Branch |
|---|---------|--------|
| 1 | [Runtime Adapter Hot-Swapping](https://dev.to/charleshornick/runtime-adapter-hot-swapping-with-ports-adapters-the-pattern-alistair-cockburn-didnt-document-56cg) | Separate repository |
| 2 | [Organizing the Application with Package-by-Component](https://dev.to/charleshornick/ports-adapters-beyond-the-theory-organizing-the-application-with-package-by-component-49m3) | `article/2-package-by-component` |
| 3 | [Isolating the Application with JPMS](https://dev.to/charleshornick/ports-adapters-beyond-the-theory-isolating-the-application-with-jpms-2gda) | `article/3-jpms-isolation` |
| 4 | **[No exceptions, only `Result`](https://dev.to/charleshornick/ports-adapters-beyond-the-theory-no-exceptions-only-result-2nf8)** | `article/4-no-exception` |
| 5 | Composition Root (coming soon) | |
| 6 | Testing in Ports & Adapters (coming soon) | |
| 7 | Architecture-Driven AI Development (coming soon) | |
| 8 | Adapter Switching Strategies (coming soon) | |
| 9 | Spring Modulith and Ports & Adapters (coming soon) | |

## Acknowledgements

This series exists because [Alistair Cockburn](https://en.wikipedia.org/wiki/Alistair_Cockburn) shared Article 1 and described it as *"an amazing (to me) use of Hexagonal Architecture"*. The architectural decisions in this codebase are grounded in [his original text](https://alistair.cockburn.us/hexagonal-architecture) and in [Hexagonal Architecture Explained](https://www.amazon.com/Hexagonal-Architecture-Explained-architecture-simplifies/dp/B0F5QSH28F) (Cockburn & Garrido de Paz, updated 1st edition, 2025).

## License

MIT, see [LICENSE](LICENSE).
