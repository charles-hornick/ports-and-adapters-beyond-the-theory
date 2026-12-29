# Article 3 — Isolating the Application with JPMS

> Part of the **"Ports & Adapters: Beyond the Theory"** series.
> Previous: [Article 2 — Organizing the Application with Package-by-Component](https://dev.to/charleshornick/ports-adapters-beyond-the-theory-organizing-the-application-with-package-by-component-49m3)

## What this article explores

Article 2 combined Ports & Adapters with Simon Brown's package-by-component to organize the application's internals. `package-private` covered 80% of the isolation, but `public` constructors and shared utility classes remained exposed.

This article closes that gap with JPMS. The Java Platform Module System adds a level of isolation above packages: **a module is closed by default**. If a package is not explicitly exported, it is invisible from outside the module, even if its classes are `public`.

Three key additions in this article:

1. **JPMS module definitions** enforce boundaries at compile time. Non-exported packages are invisible to adapters.
2. **A test console adapter** drives the application through its ports, following the approach Cockburn uses in *Hexagonal Architecture Explained*.
3. **A composition root** wires primary ports with fake secondary adapters. No Spring, no annotations, explicit wiring.

## Modules

```
ports-and-adapters-beyond-the-theory/
├── supra/                  # The application — JPMS module, exports only what adapters need
├── facade-test/            # Primary adapter — console test adapter driving the application
└── bootstrap/              # Composition root — wires everything together, has the main()
```

### `supra` — The application

The application from article 2, now with a `module-info.java` that explicitly controls visibility. Internal packages (`state/`) are not exported. Vocabulary (`race/`, `profession/`, `characteristic/`) and ports (`create/`, `define/`, `retrieve/`) are exported.

The application has **zero** dependencies on any adapter module.

### `facade-test` — Test console adapter

A primary adapter that calls the ports and prints results to the console. It proves that:
- The JPMS boundaries work (non-exported packages are inaccessible)
- The ports are correctly wired through the composition root
- The protocol (Step Builder) works end-to-end

This adapter can only see what the application exports. If it tries to access `SnapshotBuilder` or `CreationPoint`, the compiler refuses.

### `bootstrap` — Composition root

The only module that knows about all others. It instantiates the fake adapters, creates the primary ports by injecting the secondary port implementations, and passes them to the test adapter.

It also contains the fake secondary adapters: `InMemoryRaceStorage`, `InMemoryProfessionStorage` and `InMemorySnapshotStorage`. Following Cockburn's approach in the book, they allow testing the full flow without infrastructure.

```java
public class Application {
    void main() {
        // Wire secondary ports with fakes
        // Wire primary ports with secondary implementations
        // Pass to primary adapter and run
    }
}
```

No Spring. No annotations. No framework. Explicit wiring, verified at compile time.

## Package structure — `supra` module

```
be.charleshornick.supra
├── ErrorCause.java                              # exported
├── ForStoringSnapshot.java                      # exported
│
├── create/                                      # exported
│   ├── CreateCharacter.java
│   ├── ForCheckingNameUnicity.java
│   ├── Character.java                           # package-private
│   └── CharacterNameValidator.java              # package-private
│
├── define/                                      # exported
│   ├── ForLoadingSnapshot.java
│   ├── ToCharacter.java
│   ├── race/                                    # exported
│   ├── profession/                              # exported
│   └── characteristic/                          # exported
│
├── retrieve/                                    # exported
│   ├── race/
│   ├── profession/
│   └── snapshot/
│
├── race/                                        # exported — vocabulary
├── profession/                                  # exported — vocabulary
├── characteristic/                              # exported — vocabulary
│
└── state/                                       # NOT exported — internal
    ├── CreationPoint.java
    ├── CreationPointConsumer.java
    ├── InvestedPoint.java
    ├── Recorder.java
    ├── SnapshotBuilder.java
    └── snapshot/                                # exported — Snapshot, Action
        ├── Snapshot.java
        └── Action.java
```

Two levels of isolation working together:
- **JPMS** controls what leaves the module. Non-exported packages are invisible even if classes are `public`.
- **`package-private`** controls what leaves the package. Internal classes stay invisible within the module itself.

## Key decisions

### Exports are not qualified

No `exports ... to` clauses. The application does not know which modules consume its ports. This preserves Cockburn's application ignorance.

### `opens ... to` is not used

The application does not declare `opens` for reflection. Deserialization (Jackson, Gson, etc.) is the adapter's responsibility, not the application's. The application cannot know about external technologies.

### `@Transactional` stays out of the application

Transaction management belongs to the adapter or the composition root, not to the application. The same port can be wired with a JDBC adapter (needs transactions) or an in-memory adapter (doesn't). The application cannot know.

Article 4 goes further: only the composition root knows which adapters are combined, so the decision is made there.

## Tech stack

- Java 25
- [Pragmatica](https://github.com/pragmaticalabs/pragmatica) (`Result<T>`, `Option<T>`)
- JUnit 6
- AssertJ
- Maven (multi-module with JPMS)

No Spring. No framework. No annotations in the application.

## Run

Requires JDK 25. From the root of the repository:

```bash
mvn install
mvn -pl bootstrap exec:java -Dexec.mainClass="be.charleshornick.supra.bootstrap.Application"
```

`mvn install` runs the tests, then makes the modules available to `bootstrap`.

## Series overview

| # | Article | Branch |
|---|---------|--------|
| 1 | [Runtime Adapter Hot-Swapping](https://dev.to/charleshornick/runtime-adapter-hot-swapping-with-ports-adapters-the-pattern-alistair-cockburn-didnt-document-56cg) | Separate repository |
| 2 | [Organizing the Application with Package-by-Component](https://dev.to/charleshornick/ports-adapters-beyond-the-theory-organizing-the-application-with-package-by-component-49m3) | `article/2-package-by-component` |
| 3 | **Isolating the Application with JPMS** | `article/3-jpms-isolation` |
| 4 | [No exceptions, only `Result`](https://dev.to/charleshornick/ports-adapters-beyond-the-theory-no-exceptions-only-result-2nf8) | `article/4-no-exception` |
| 5 | Composition Root (coming soon) | |
| 6 | Testing in Ports & Adapters (coming soon) | |
| 7 | Architecture-Driven AI Development (coming soon) | |
| 8 | Adapter Switching Strategies (coming soon) | |
| 9 | Spring Modulith and Ports & Adapters (coming soon) | |

## Acknowledgements

This series exists because [Alistair Cockburn](https://en.wikipedia.org/wiki/Alistair_Cockburn) shared Article 1 and described it as *"an amazing (to me) use of Hexagonal Architecture"*. The architectural decisions in this codebase are grounded in [his original text](https://alistair.cockburn.us/hexagonal-architecture) and in [Hexagonal Architecture Explained](https://www.amazon.com/Hexagonal-Architecture-Explained-architecture-simplifies/dp/B0F5QSH28F) (Cockburn & Garrido de Paz, updated 1st edition, 2025).

## License

MIT — see [LICENSE](LICENSE).
