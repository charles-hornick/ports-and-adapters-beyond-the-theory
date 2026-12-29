# Ports & Adapters: Beyond the Theory

Companion code for the **"Ports & Adapters: Beyond the Theory"** article series. Each article tackles a real challenge that Alistair Cockburn's original pattern intentionally left open.

The articles are published in English on [dev.to](https://dev.to/charleshornick/series/40777) and in French on [charles-hornick.be](https://charles-hornick.be).

## The application

An RPG character creation system, with real business rules:

- A race and a profession can exclude each other. The last choice wins and removes the other: an elf who becomes a warrior has to choose a race again.
- Each character starts with 12 creation points. Races and professions have a cost.
- Every change creates a new snapshot of the character, so its history is never lost.

Simple enough to understand in minutes. Complex enough to demonstrate real design decisions.

## Article series

There is no code on this branch: each article has its own, with a README that explains how to run it.

| # | Article | Branch |
|---|---------|--------|
| 1 | [Runtime Adapter Hot-Swapping](https://dev.to/charleshornick/runtime-adapter-hot-swapping-with-ports-adapters-the-pattern-alistair-cockburn-didnt-document-56cg) | Separate repository |
| 2 | [Organizing the Application with Package-by-Component](https://dev.to/charleshornick/ports-adapters-beyond-the-theory-organizing-the-application-with-package-by-component-49m3) | `article/2-package-by-component` |
| 3 | [Isolating the Application with JPMS](https://dev.to/charleshornick/ports-adapters-beyond-the-theory-isolating-the-application-with-jpms-2gda) | `article/3-jpms-isolation` |
| 4 | [No exceptions, only `Result`](https://dev.to/charleshornick/ports-adapters-beyond-the-theory-no-exceptions-only-result-2nf8) | `article/4-no-exception`<br>`article/4-exception-counter-example` |
| 5 | Composition Root (coming soon) | |
| 6 | Testing in Ports & Adapters (coming soon) | |
| 7 | Architecture-Driven AI Development (coming soon) | |
| 8 | Adapter Switching Strategies (coming soon) | |
| 9 | Spring Modulith and Ports & Adapters (coming soon) | |

- Article 1 uses another application, in [its own repository](https://github.com/charles-hornick/adapter-hotswap-spring).
- Article 4 has two branches: `article/4-exception-counter-example` shows the problem, `article/4-no-exception` solves it.

To get the code of an article:

```bash
git clone https://github.com/charles-hornick/ports-and-adapters-beyond-the-theory.git
cd ports-and-adapters-beyond-the-theory
git switch article/4-no-exception
```

## Tech stack

- Java 25
- Maven (multi-module, with JPMS from article 3)
- [Pragmatica](https://github.com/pragmaticalabs/pragmatica) (`Result<T>`, `Option<T>`)
- Spring Boot 4, from article 4, and never in the application
- JUnit 6 and AssertJ

## About

This project is maintained by [Charles Hornick](https://charles-hornick.be), a Java expert with 15 years of experience specializing in refactoring and legacy rescue.

The series exists because [Alistair Cockburn](https://en.wikipedia.org/wiki/Alistair_Cockburn), creator of the Ports & Adapters pattern and co-author of the Agile Manifesto, shared Article 1 and described it as *"an amazing (to me) use of Hexagonal Architecture"*.

## License

This project is licensed under the MIT License. See the [LICENSE](LICENSE) file for details.
