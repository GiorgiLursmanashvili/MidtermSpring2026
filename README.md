# UNO CLI

A standalone command-line UNO-like game in Java.

The project is built with **Maven** (via the bundled Maven Wrapper, so no
local Maven install is required), runs its tests through the build tool, logs
key game events with `java.util.logging`, and ships with a `Dockerfile`.

Requirements: a JDK (17 or newer) for local builds, or just Docker for the
containerized build/run. The Maven Wrapper downloads the correct Maven version
automatically on first use.

## Quick command reference

| Task            | Command                                                              |
| --------------- | ------------------------------------------------------------------- |
| Build / compile | `./mvnw -q -DskipTests compile`                                     |
| Test            | `./mvnw test`                                                       |
| Run             | `java -jar target/uno-1.0.0.jar --bots 3 --games 1 --quiet`         |
| Play to target  | `java -jar target/uno-1.0.0.jar --human --bots 2 --target 500`      |
| Package         | `./mvnw -DskipTests package`                                        |
| Docker build    | `docker build -t uno:1.0 .`                                         |
| Docker run      | `docker run --rm uno:1.0`                                           |

On Windows use `mvnw.cmd` instead of `./mvnw`.

## Local build

```bash
./mvnw -q -DskipTests compile
```

## Local test

Runs the JUnit characterization suite (`src/test/java/SelfTestTest.java`)
through Maven, with no manual classpath setup:

```bash
./mvnw test
```

## Package creation

Produces the runnable jar at `target/uno-1.0.0.jar`:

```bash
./mvnw -DskipTests package
```

Drop `-DskipTests` to run the tests as part of packaging.

## Local run

After packaging, run the jar directly:

```bash
java -jar target/uno-1.0.0.jar --bots 3 --games 1 --quiet
```

Or run through Maven without packaging:

```bash
./mvnw exec:java -Dexec.args="--bots 3 --games 1 --quiet"
```

Interactive game against bots:

```bash
java -jar target/uno-1.0.0.jar --human --bots 2 --games 1
```

Play a multi-round match until a player reaches a target score (a full UNO
match; `--target` overrides `--games`):

```bash
java -jar target/uno-1.0.0.jar --human --bots 2 --target 500
```

When you are down to one card the game asks you to call UNO; declining draws a
two-card penalty.

Card input examples:

```text
R5   red 5
YS   yellow skip
BR   blue reverse
G+2  green draw two
W    wild
W4   wild draw four
draw draw a card
```

The convenience scripts `scripts/compile.sh`, `scripts/test.sh`, and
`scripts/run.sh` are thin wrappers over these Maven commands.

## Docker build

The multi-stage `Dockerfile` compiles, tests, and packages the application
from the repository contents, then runs it on a JRE-only image:

```bash
docker build -t uno:1.0 .
```

## Docker run

```bash
docker run --rm uno:1.0
```

The default command plays a short bot game. Override the arguments to change
the game, and add `-it` for an interactive human game:

```bash
docker run --rm uno:1.0 --bots 4 --games 2
docker run --rm -it uno:1.0 --human --bots 2
```

## Logging

Game events (game start, player turn, card played, card drawn, invalid input,
game end) are logged with `java.util.logging` to **stderr**, configured by
`src/main/resources/logging.properties`. Player-facing game text stays on
**stdout**, so logs never replace the CLI output. To see only the game:

```bash
java -jar target/uno-1.0.0.jar --bots 3 --games 1 2>/dev/null
```

## Game history (persistence)

Finished sessions are saved to an embedded **H2** database via **JPA/Hibernate**
(players, scores, rounds, winner, timestamp). Results are written automatically
at the end of a run; no setup is needed.

View the history and statistics reports:

```bash
java -jar target/uno-1.0.0.jar --report
```

This prints recent games, player win counts, and highest scores. Run the
persistence tests (isolated in-memory H2) with:

```bash
./mvnw test -Dtest=JpaGameResultRepositoryTest
```

See [docs/database.md](docs/database.md) for the database, ORM, schema, tests,
and usage details.

## Rules

See [docs/rules-supported.md](docs/rules-supported.md) for the UNO rules this
project implements and the variants or simplifications used. `docs/rules.html`
holds the original midterm rule notes.

## Final project materials

* [docs/rules-supported.md](docs/rules-supported.md): supported rules and variants
* [docs/final-report.md](docs/final-report.md): final report (rules, CLI,
  architecture, tests, limitations)

## Midterm materials

* `docs/midterm-exam.md`: midterm brief
* `docs/rubric.md`: grading rubric
* `docs/refactoring-guide.md`: suggested refactoring path
