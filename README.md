# Article 5: where a transaction ends

> This branch is a demonstration, not a starting point. The code of article 5 is on [`article/5-composition-root`](https://github.com/charles-hornick/ports-and-adapters-beyond-the-theory/tree/article/5-composition-root).

Part of the **"Ports & Adapters: Beyond the Theory"** series.

## What this branch shows

In article 5, the composition root gives each command its own transaction. Two situations break this: a command that sends other commands, and an event published before the commit. Both can be replayed here, with the real composition and an SQLite database in memory.

Everything is in the tests of `bootstrap`. The production code is the one of `article/5-composition-root`.

## Reproduce it

Requires JDK 25.

```bash
mvn -pl bootstrap -am test -Dtest='TestThatSending*,TestThatPublishing*' -Dsurefire.failIfNoSpecifiedTests=false
```

The tests are green: they describe what happens, not what should happen.

### 1. A handler that sends commands

Four creations: `Astrid`, `Brom`, `Astrid`, `Cedany`. The third one is a duplicate, and the sender accepts this failure.

| Who sends the commands | Answers | Stored |
|---|---|---|
| A caller, in front of the bus | success, success, conflict, success | `Astrid`, `Brom`, `Cedany` |
| A handler, behind the bus | success, success, conflict, success | nothing |

The answers are the same. In the second case, the four commands have joined the transaction of the handler that sends them. The duplicate marks it for rollback, and the commit is refused once everything is done.

This is why a command is an atomic unit, and why its handler never calls the bus.

### 2. An event published before or after the commit

A command creates `Astrid` and publishes an event. A synchronous listener reacts with a second command, which fails because `Brom` already exists.

| Order of the decorators, behind the defect barrier | Answer to the first command | `Astrid` |
|---|---|---|
| `Publishing(Transactional(handler))` | success | stored |
| `Transactional(Publishing(handler))` | `handler.defect` | not stored |

The handlers and the decorators are the same. Only their order changes, and only the composition root knows it.

## Where to look

| File, in the tests of `bootstrap` | What it does |
|---|---|
| `TestThatSendingSeveralCommandsShould` | the same commands, sent from both sides of the bus |
| `TestThatPublishingAnEventShould` | the same decorators, stacked in both orders |
| `PublishingCommandDecorator` | publishes an event when a command succeeds. Supra does not need it, so it stays in the tests |

## Series overview

| # | Article | Branch |
|---|---------|--------|
| 1 | [Runtime Adapter Hot-Swapping](https://dev.to/charleshornick/runtime-adapter-hot-swapping-with-ports-adapters-the-pattern-alistair-cockburn-didnt-document-56cg) | Separate repository |
| 2 | [Organizing the Application with Package-by-Component](https://dev.to/charleshornick/ports-adapters-beyond-the-theory-organizing-the-application-with-package-by-component-49m3) | `article/2-package-by-component` |
| 3 | [Isolating the Application with JPMS](https://dev.to/charleshornick/ports-adapters-beyond-the-theory-isolating-the-application-with-jpms-2gda) | `article/3-jpms-isolation` |
| 4 | [No exceptions, only `Result`](https://dev.to/charleshornick/ports-adapters-beyond-the-theory-no-exceptions-only-result-2nf8) | `article/4-no-exception`<br>`article/4-exception-counter-example` |
| 5 | **Composition Root** (coming soon) | `article/5-composition-root`<br>`article/5-transaction-boundaries` |
| 6 | Testing in Ports & Adapters (coming soon) | |
| 7 | Architecture-Driven AI Development (coming soon) | |
| 8 | Adapter Switching Strategies (coming soon) | |
| 9 | Spring Modulith and Ports & Adapters (coming soon) | |

## Acknowledgements

This series exists because [Alistair Cockburn](https://en.wikipedia.org/wiki/Alistair_Cockburn) shared Article 1 and described it as *"an amazing (to me) use of Hexagonal Architecture"*. The architectural decisions in this codebase are grounded in [his original text](https://alistair.cockburn.us/hexagonal-architecture) and in [Hexagonal Architecture Explained](https://www.amazon.com/Hexagonal-Architecture-Explained-architecture-simplifies/dp/B0F5QSH28F) (Cockburn & Garrido de Paz, updated 1st edition, 2025).

## License

MIT, see [LICENSE](LICENSE).
