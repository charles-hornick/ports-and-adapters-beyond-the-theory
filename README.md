# Article 4: the counter-example

> **Do not copy this code.** This branch shows the problem that article 4 solves. The solution is on [`article/4-no-exception`](https://github.com/charles-hornick/ports-and-adapters-beyond-the-theory/tree/article/4-no-exception).

Part of the **"Ports & Adapters: Beyond the Theory"** series.

## What this branch shows

Two primary adapters create characters through the same port, `CreateCharacter`: a REST facade and a scheduled batch. Here, the port reports a business failure by throwing an exception.

- The REST facade is protected by a global `@RestControllerAdvice`.
- The batch is not, and nothing says so: it compiles, and every test is green.

Only the creation of a character is written this way. The other use cases still return a `Result`.

## Reproduce it

Requires JDK 25.

```bash
mvn verify
java -jar bootstrap/target/character-creation.jar --spring.profiles.active=sqlite,batch
```

Two seconds after startup, the batch imports six names: `Zaela`, `Elandra`, `Thusk`, `Zaela`, `Mirelle`, `Kazadin`. The fourth one is a duplicate.

```
INFO  imported character 'Zaela'
INFO  imported character 'Elandra'
INFO  imported character 'Thusk'
ERROR Unexpected error occurred in scheduled task

CharacterAlreadyExistsException: Character 'Zaela' already exists
```

`Mirelle` and `Kazadin` are never imported, and no log line mentions them.

Send the same duplicate through REST:

```bash
curl -i -X POST localhost:8080/characters -H 'Content-Type: application/json' -d '{"characterName":"Zaela"}'
```

The answer is a clean `409`. Same port, same exception, two outcomes.

Then restart the application with the same `supra.db`: the batch stops at the first name and imports nothing. Delete the file to start over.

## The same list with `Result`

| | This branch | `article/4-no-exception` |
|---|---|---|
| Characters imported | 3 of 6 | 5 of 6 |
| The duplicate | a stack trace that ends the run | `skipped character 'Zaela'` |
| `Mirelle` and `Kazadin` | never processed | imported |
| Summary | none | `import finished: 5/6 characters created` |
| The duplicate through REST | 409 | 409 |

## Where to look

| File | What it does |
|---|---|
| `CreateCharacter` and `ForRegisteringName` | throw, and only their Javadoc says so |
| `RestExceptionHandler` | translates the exceptions, for HTTP requests only |
| `CharacterImportScheduler` | calls the port as if nothing could fail |
| `ImportCharacterHandler` | declares a `Result`, but lets the exception through |

## Series overview

| # | Article | Branch |
|---|---------|--------|
| 1 | [Runtime Adapter Hot-Swapping](https://dev.to/charleshornick/runtime-adapter-hot-swapping-with-ports-adapters-the-pattern-alistair-cockburn-didnt-document-56cg) | Separate repository |
| 2 | [Organizing the Application with Package-by-Component](https://dev.to/charleshornick/ports-adapters-beyond-the-theory-organizing-the-application-with-package-by-component-49m3) | `article/2-package-by-component` |
| 3 | [Isolating the Application with JPMS](https://dev.to/charleshornick/ports-adapters-beyond-the-theory-isolating-the-application-with-jpms-2gda) | `article/3-jpms-isolation` |
| 4 | **[No exceptions, only `Result`](https://dev.to/charleshornick/ports-adapters-beyond-the-theory-no-exceptions-only-result-2nf8)** | `article/4-no-exception`<br>`article/4-exception-counter-example` |
| 5 | Composition Root (coming soon) | |
| 6 | Testing in Ports & Adapters (coming soon) | |
| 7 | Architecture-Driven AI Development (coming soon) | |
| 8 | Adapter Switching Strategies (coming soon) | |
| 9 | Spring Modulith and Ports & Adapters (coming soon) | |

## Acknowledgements

This series exists because [Alistair Cockburn](https://en.wikipedia.org/wiki/Alistair_Cockburn) shared Article 1 and described it as *"an amazing (to me) use of Hexagonal Architecture"*. His words are about Article 1, not about this branch.

## License

MIT — see [LICENSE](LICENSE).
