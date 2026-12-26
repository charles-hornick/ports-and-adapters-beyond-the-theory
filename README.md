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

## License

MIT — see [LICENSE](LICENSE).
