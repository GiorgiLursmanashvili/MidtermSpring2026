# Game History Database (Assignment 5)

The game persists each finished session (a "game") and exposes simple
history/statistics reports.

## Selected database

**H2** — an embedded Java SQL database.

- **Runtime:** a file database under `target/uno-db/uno.mv.db`. It survives
  normal runs and is recreated by `mvn clean` (it lives under build output and
  is not committed).
- **Tests:** an isolated in-memory database (a fresh one per test), so tests
  never depend on local machine state or the runtime file.

The default H2 user is `sa` with an empty password (standard for a local,
embedded database). No credentials are hard-coded in the Java source; the
connection settings live in `src/main/resources/META-INF/persistence.xml`.

## Selected ORM / persistence framework

**Jakarta Persistence (JPA) with Hibernate ORM** as the provider.

- Persistence unit: `uno` (see `persistence.xml`).
- Schema is generated automatically from the entity mappings
  (`hibernate.hbm2ddl.auto=update`).
- All JPQL/SQL lives behind a repository
  (`persistence.JpaGameResultRepository`); the game code only depends on the
  `persistence.GameResultRepository` interface.

## Schema

Three tables are created automatically from the JPA entities:

| Table         | Entity              | Columns                                            |
| ------------- | ------------------- | -------------------------------------------------- |
| `players`     | `PlayerEntity`      | `id`, `name` (unique)                              |
| `games`       | `GameEntity`        | `id`, `played_at`, `rounds`, `winner_id` → players |
| `game_scores` | `GameScoreEntity`   | `id`, `game_id` → games, `player_id` → players, `score` |

Relationships: a game has many scores (one per player), each score and each
game's winner reference a player. This covers players, games, rounds, scores,
winner, and timestamp.

No manual schema script is required — the schema is created on first use. (The
mapping is the source of truth.)

## How to run the persistence tests

```bash
./mvnw test
```

This runs `persistence.JpaGameResultRepositoryTest`, which exercises save and
all three queries against a throwaway in-memory H2 database. To run only the
persistence tests:

```bash
./mvnw test -Dtest=JpaGameResultRepositoryTest
```

## How to view game history / statistics

Play some games first (results are saved automatically at the end of a run):

```bash
java -jar target/uno-1.0.0.jar --bots 3 --games 2
```

Then print the reports:

```bash
java -jar target/uno-1.0.0.jar --report
```

`--report` prints three sections:

- **Recent games** — timestamp, rounds, winner, player count
- **Player win counts** — games won per player
- **Highest scores** — top individual scores

## Notes

- Running on a very new JDK? Hibernate uses Byte Buddy; the app sets
  `net.bytebuddy.experimental=true` (and the test build sets it too) so it runs
  on JDKs newer than the bundled Byte Buddy officially supports.
- Inside Docker the database file lives in the container's `target/uno-db`; it
  is per-container unless a volume is mounted.
