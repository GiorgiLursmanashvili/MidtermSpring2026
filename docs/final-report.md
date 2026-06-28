# Final project report

A command-line UNO game in Java, continuing the midterm project. This report
covers the rules that are implemented, how the game is played, how the code keeps
the rules separate from the CLI, the tests that were added, and the limitations
that remain.

## UNO rules implemented

The project implements the full feature menu from the rules reference. The
card-by-card breakdown, with the variants chosen, is in
[rules-supported.md](rules-supported.md). The main points:

- Deck composition: the full 108-card deck (`GameController.buildDeck`).
- Legal play: match by color, number, or action type, plus wilds (`Card.isLegal`).
- Action cards: Skip, Reverse (Skip-like with two players), and Draw Two
  (`SkipEffect`, `ReverseEffect`, `DrawTwoEffect`).
- Wild cards: Wild and Wild Draw Four, with a chosen color that governs later
  legality (`DrawFourEffect` and the wild branch of `GameController.executePlay`).
- Draw and pass: draw one and play it if legal, otherwise pass, reshuffling the
  discard when the draw pile empties (`GameState.draw`).
- UNO call and penalty: one-card detection and a two-card penalty for a missed
  call (`GameController.missedUnoCall` and `applyUnoPenalty`).
- Scoring and multi-round target: opponents' cards are scored to the round
  winner, and `--target N` runs rounds until a player reaches the target
  (`GameController.handPoints` and `playToTarget`).

## Playing from the CLI

Build and run (the [README](../README.md) has the full command table):

```bash
./mvnw -DskipTests package
java -jar target/uno-1.0.0.jar --human --bots 2 --target 500
```

The flags:

| Flag | Effect |
| ---- | ------ |
| `--human` | add a human player (otherwise every player is a bot) |
| `--bots N` | number of bot players (2 to 4 players in total) |
| `--target N` | play rounds until a player reaches N points |
| `--games N` | play a fixed number of rounds when `--target` is not set |
| `--quiet` | suppress per-turn output |
| `--seed N` | fixed shuffle for reproducible games |
| `--report` | print the saved game-history reports |

On your turn the game prints the up card and your hand, with each card shown as
`index:code`, for example `0:R5 1:GS 2:W`. Enter a card's index or its code
(`R5`, `GS`, `BR`, `G+2`, `W`, `W4`) to play it, or `draw` to draw. If a drawn
card is legal, the game asks whether to play it. Playing a wild prompts for a
color (`R/Y/G/B`). When you are down to one card the game asks you to call UNO,
and declining draws two penalty cards. Bad input is rejected and asked again
instead of crashing.

## How the rules stay separate from the CLI

The game logic runs without any console input:

- `Card` holds card identity, parsing (`Card.of`), point values, and the
  `isLegal` check. It does no I/O.
- `GameState` is the mutable table: draw and discard piles, players, direction,
  active color, turn rotation (`next`), and drawing with reshuffle (`draw`).
- `CardEffect` and its implementations (`SkipEffect`, `ReverseEffect`,
  `DrawTwoEffect`, `DrawFourEffect`, `NumberEffect`) each apply one action card
  to the `GameState`, chosen from `Card.Rank`.
- `GameController` runs a round and a match. Its rule helpers (`buildDeck`,
  `handPoints`, `missedUnoCall`, `applyUnoPenalty`, `targetReached`,
  `winnerIndex`, `chooseBotCard`, `chooseBotColor`) are static and free of side
  effects, so tests call them directly.
- `GameView` is the only class that reads `System.in` or writes player output.
  The controller talks to it through methods like `askColor`, `askUno`,
  `displayPlay`, and `displayMatchWinner`.
- `Main` handles argument parsing, wiring, and persistence.

Because the controller depends on `GameView` rather than on `Scanner` or
`System.out`, a whole multi-round match can run inside a test in quiet mode with
bot players and no console input. `GameRulesTest.multiRoundMatchRunsToTarget`
does exactly that. The CLI is one caller of the rules, not where the rules live.

Finished sessions are saved to an embedded H2 database through JPA/Hibernate (the
`persistence` package); see [database.md](database.md).

## Tests added

Everything runs through `./mvnw test`, which is 27 tests in total. The final
project adds `src/test/java/GameRulesTest.java`:

- `deckComposition`: 108 cards with the right per-color and wild counts.
- `skipPassesTheNextPlayer`: Skip costs the next player their turn.
- `reverseChangesDirectionWithThreePlayers` and
  `reverseActsLikeSkipWithTwoPlayers`: the direction change and the two-player
  variant.
- `drawTwoDealsTwoAndSkips`: Draw Two deals two and skips.
- `wildIsAlwaysLegalAndChosenColorGoverns`: wild legality and the chosen color.
- `wildDrawFourDealsFourAndSkips`: Wild Draw Four deals four and skips.
- `passesWhenNoLegalCardExists`, `drawnLegalCardIsPlayable`,
  `drawReshufflesDiscardWhenDeckEmpties`: the draw and pass flow and the reshuffle.
- `missedUnoCallIsDetectedAndPenalized`, `noUnoPenaltyWithMoreThanOneCard`: the
  UNO call and penalty.
- `handPointsSumsCardValues`, `targetAndWinnerHelpers`,
  `multiRoundMatchRunsToTarget`: scoring and the multi-round target.

These run alongside the existing `SelfTestTest` characterization tests and the
`JpaGameResultRepositoryTest` persistence tests against in-memory H2. No test is
skipped or disabled.

## Limitations

- No Wild Draw Four challenge rule, and no Draw Two or Draw Four stacking.
- Bots are simple and always call UNO, so the missed-UNO penalty only comes up in
  a human game.
- The penalty applies right away rather than letting another player catch the
  missed call before the next turn.
- An action card flipped as the opening card has no special effect; only an
  opening Wild is redrawn.
- The player count is fixed at 2 to 4, and the target score is passed in per run
  rather than set during the game.
