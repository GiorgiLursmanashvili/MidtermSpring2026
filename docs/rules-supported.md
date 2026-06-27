# Supported UNO rules

This document lists which rules from the local `Final_Project_UNO_rules_reference.md`
are implemented, and the variants or simplifications this project uses. The
reference document is kept locally and is not tracked in the repository.

## Summary

| Rule | Status | Notes |
| ---- | ------ | ----- |
| Correct deck composition | Implemented | Full 108-card deck |
| Legal play validation | Implemented | Color, number, action, or wild |
| Skip | Implemented | Next player loses their turn |
| Reverse | Implemented | Acts like Skip with two players |
| Draw Two | Implemented | No stacking |
| Wild | Implemented | Player or bot chooses the color |
| Wild Draw Four | Implemented | No challenge rule |
| Draw and pass | Implemented | Draw one, play it if legal, else pass |
| UNO call and penalty | Implemented | Two-card penalty for a missed call |
| Round scoring | Implemented | Winner scores opponents' cards |
| Multi-round target | Implemented | `--target N`, 500 is a common goal |

## Deck composition

`GameController.buildDeck()` builds the classic 108-card deck: four colors
(R, Y, G, B), one 0 and two each of 1 to 9 per color, two each of Skip, Reverse,
and Draw Two per color, four Wild, and four Wild Draw Four. `GameRulesTest.deckComposition`
checks the counts.

## Legal play validation

`Card.isLegal(upCard, calledColor)` accepts a card when it matches the active
color, matches the top card's number, matches the top card's action type, or is
a Wild or Wild Draw Four. After a wild card the chosen color becomes the active
color. Anything else is rejected. Covered by `SelfTestTest.isLegalBehavior` and
`GameRulesTest.wildIsAlwaysLegalAndChosenColorGoverns`.

## Skip

`SkipEffect` advances the turn twice, so the next player loses their turn.
Covered by `GameRulesTest.skipPassesTheNextPlayer`.

## Reverse

`ReverseEffect` flips the play direction. With exactly two players, Reverse is
treated like Skip: the opponent loses their turn and the player who played it
goes again. Covered by `reverseChangesDirectionWithThreePlayers` and
`reverseActsLikeSkipWithTwoPlayers`.

## Draw Two

`DrawTwoEffect` makes the next player draw two cards and lose their turn. A Draw
Two cannot be answered with another Draw Two, so there is no stacking. Covered by
`GameRulesTest.drawTwoDealsTwoAndSkips`.

## Wild

When a Wild is played the player chooses the next active color. A human is
prompted; a bot calls its majority color through `GameController.chooseBotColor`.
The next player then takes a normal turn. Covered by
`wildIsAlwaysLegalAndChosenColorGoverns`.

## Wild Draw Four

`DrawFourEffect` lets the player choose the color, makes the next player draw
four cards, and skips that player. There is no challenge rule, which is one of
the accepted simplifications. Covered by `wildDrawFourDealsFourAndSkips`.

## Draw and pass

This project draws one card and plays it immediately if it is legal, otherwise
the player passes. A human is asked whether to play a legal drawn card; a bot
plays it automatically. When the draw pile runs out, the discard pile is
reshuffled into it. Covered by `passesWhenNoLegalCardExists`,
`drawnLegalCardIsPlayable`, and `drawReshufflesDiscardWhenDeckEmpties`.

## UNO call and missed-UNO penalty

When a play leaves a player with one card, `GameController.missedUnoCall` detects
the one-card state. The call is required at the moment the player reaches one
card. Bots always call. A human is asked `Call UNO? y/n`; answering anything
other than `y` or `yes` counts as a missed call and draws two penalty cards
through `GameController.applyUnoPenalty`. Covered by
`missedUnoCallIsDetectedAndPenalized` and `noUnoPenaltyWithMoreThanOneCard`.

To see the penalty during play, start a human game with `--human`, play your
second-to-last card, and decline the UNO prompt.

## Round scoring and multi-round target

When a player empties their hand they win the round and score the total value of
the cards left in every opponent's hand. Number cards count their face value,
Skip, Reverse, and Draw Two count 20, and Wild and Wild Draw Four count 50
(`GameController.handPoints`).

With `--target N` the game plays repeated rounds, adding to each player's running
total, until someone reaches N points and wins the match
(`GameController.playToTarget` and `winnerIndex`). 500 is a common target.
Without `--target`, the game plays a fixed number of rounds set by `--games N`.
Covered by `handPointsSumsCardValues`, `targetAndWinnerHelpers`, and
`multiRoundMatchRunsToTarget`.

## Simplifications and deviations

- If the first flipped card is a Wild, it is set aside and another card is
  flipped. Other action cards dealt as the starting card get no special opening
  effect.
- No Wild Draw Four challenge rule.
- No Draw Two or Draw Four stacking.
- Bots use simple deterministic heuristics and always call UNO.
- Reverse with two players acts as Skip, which matches standard UNO.
- The game supports 2 to 4 players.
