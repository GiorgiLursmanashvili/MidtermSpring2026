import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Random;
import java.util.Scanner;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Rule-level tests for the final project. These exercise the game logic
 * directly (deck, action-card effects, wild colors, draw/pass, UNO penalty,
 * scoring and the multi-round target) without any console input, which keeps
 * the rules testable independently of the CLI.
 */
class GameRulesTest {

    // --- small builders so each test reads as data, not setup -------------

    private static ArrayList<Card> hand(String... codes) {
        ArrayList<Card> cards = new ArrayList<>();
        for (String code : codes) {
            cards.add(Card.of(code));
        }
        return cards;
    }

    private static ArrayList<Player> bots(int count) {
        ArrayList<Player> players = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            players.add(new Player("Bot" + (i + 1), false));
        }
        return players;
    }

    private static GameState state(ArrayList<Player> players, int current, ArrayList<Card> deck) {
        return new GameState(Card.of("R0"), "", 1, current, deck,
                new ArrayList<>(), players, true, new Random(1));
    }

    private static long count(ArrayList<Card> deck, Card.Rank rank) {
        return deck.stream().filter(c -> c.rank == rank).count();
    }

    // --- 1.1 deck composition --------------------------------------------

    @Test
    void deckComposition() {
        ArrayList<Card> deck = GameController.buildDeck();
        assertEquals(108, deck.size(), "classic UNO deck has 108 cards");
        assertEquals(4, count(deck, Card.Rank.WILD), "four Wild cards");
        assertEquals(4, count(deck, Card.Rank.WILD_DRAW_FOUR), "four Wild Draw Four cards");
        assertEquals(8, count(deck, Card.Rank.SKIP), "two Skip per color");
        assertEquals(8, count(deck, Card.Rank.REVERSE), "two Reverse per color");
        assertEquals(8, count(deck, Card.Rank.DRAW_TWO), "two Draw Two per color");

        for (Card.Color color : new Card.Color[]{Card.Color.R, Card.Color.Y, Card.Color.G, Card.Color.B}) {
            long zeros = deck.stream().filter(c -> c.color == color && c.number == 0).count();
            assertEquals(1, zeros, "one 0 card in " + color);
            for (int n = 1; n <= 9; n++) {
                final int number = n;
                long copies = deck.stream()
                        .filter(c -> c.color == color && c.rank == Card.Rank.NUMBER && c.number == number)
                        .count();
                assertEquals(2, copies, "two " + color + number + " cards");
            }
        }
    }

    // --- 1.3 Skip ---------------------------------------------------------

    @Test
    void skipPassesTheNextPlayer() {
        ArrayList<Player> players = bots(3);
        GameState s = state(players, 0, hand());
        new SkipEffect(s).apply();
        assertEquals(2, s.currentPlayer, "player 1 is skipped, play resumes at player 2");
    }

    // --- 1.4 Reverse ------------------------------------------------------

    @Test
    void reverseChangesDirectionWithThreePlayers() {
        ArrayList<Player> players = bots(3);
        GameState s = state(players, 0, hand());
        new ReverseEffect(s).apply();
        assertEquals(-1, s.direction, "direction flips");
        assertEquals(2, s.currentPlayer, "play now moves to the previous player");
    }

    @Test
    void reverseActsLikeSkipWithTwoPlayers() {
        ArrayList<Player> players = bots(2);
        GameState s = state(players, 0, hand());
        new ReverseEffect(s).apply();
        assertEquals(0, s.currentPlayer, "the opponent is skipped, the player goes again");
    }

    // --- 1.5 Draw Two -----------------------------------------------------

    @Test
    void drawTwoDealsTwoAndSkips() {
        ArrayList<Player> players = bots(3);
        GameState s = state(players, 0, hand("R1", "R2"));
        new DrawTwoEffect(s).apply();
        assertEquals(2, players.get(1).hand.size(), "the next player draws two");
        assertEquals(2, s.currentPlayer, "and loses their turn");
    }

    // --- 1.6 Wild ---------------------------------------------------------

    @Test
    void wildIsAlwaysLegalAndChosenColorGoverns() {
        assertTrue(Card.of("W").isLegal(Card.of("R5"), ""), "a Wild may always be played");
        assertTrue(Card.of("B2").isLegal(Card.of("W"), "B"), "matches the called color");
        assertFalse(Card.of("R2").isLegal(Card.of("W"), "B"), "off-color play rejected after Wild");
        assertEquals("B", GameController.chooseBotColor(hand("B1", "B7", "R3")),
                "a bot calls its majority color");
    }

    // --- 1.7 Wild Draw Four ----------------------------------------------

    @Test
    void wildDrawFourDealsFourAndSkips() {
        ArrayList<Player> players = bots(3);
        GameState s = state(players, 0, hand("R1", "R2", "R3", "R4", "R5"));
        new DrawFourEffect(s).apply();
        assertEquals(4, players.get(1).hand.size(), "the next player draws four");
        assertEquals(2, s.currentPlayer, "and loses their turn");
    }

    // --- 1.8 Draw / Pass --------------------------------------------------

    @Test
    void passesWhenNoLegalCardExists() {
        assertEquals(-1, GameController.chooseBotCard(hand("B1", "Y7"), Card.of("R0"), ""),
                "no legal play means draw/pass");
    }

    @Test
    void drawnLegalCardIsPlayable() {
        assertTrue(Card.of("R7").isLegal(Card.of("R0"), ""),
                "a freshly drawn matching card may be played");
    }

    @Test
    void drawReshufflesDiscardWhenDeckEmpties() {
        ArrayList<Player> players = bots(2);
        ArrayList<Card> deck = hand("R5");
        GameState s = new GameState(Card.of("R0"), "", 1, 0, deck,
                hand("G3"), players, true, new Random(1));
        assertEquals("R5", s.draw().toString(), "draws the only deck card");
        assertEquals("G3", s.draw().toString(), "then reshuffles the discard pile");
    }

    // --- 1.9 UNO call and penalty ----------------------------------------

    @Test
    void missedUnoCallIsDetectedAndPenalized() {
        ArrayList<Player> players = bots(1);
        Player p = players.get(0);
        p.hand.add(Card.of("G5"));               // one card left
        GameState s = state(players, 0, hand("R1", "R2"));

        assertTrue(GameController.missedUnoCall(p, false), "one card and no call is a miss");
        assertFalse(GameController.missedUnoCall(p, true), "calling UNO avoids the penalty");

        GameController.applyUnoPenalty(p, s);
        assertEquals(3, p.hand.size(), "the penalty adds two cards");
    }

    @Test
    void noUnoPenaltyWithMoreThanOneCard() {
        ArrayList<Player> players = bots(1);
        players.get(0).hand.add(Card.of("G5"));
        players.get(0).hand.add(Card.of("G6"));
        assertFalse(GameController.missedUnoCall(players.get(0), false),
                "two cards is not a one-card state");
    }

    // --- 1.10 Scoring and multi-round target -----------------------------

    @Test
    void handPointsSumsCardValues() {
        assertEquals(75, GameController.handPoints(hand("R5", "GS", "W")),
                "5 + 20 (Skip) + 50 (Wild)");
    }

    @Test
    void targetAndWinnerHelpers() {
        int[] scores = {120, 530, 90};
        assertTrue(GameController.targetReached(scores, 3, 500), "player 1 has reached 500");
        assertFalse(GameController.targetReached(scores, 3, 600), "nobody has 600 yet");
        assertEquals(1, GameController.winnerIndex(scores, 3), "highest score wins");
    }

    @Test
    void multiRoundMatchRunsToTarget() {
        GameView quiet = new GameView(true, new Scanner(""));
        GameController controller = new GameController(true, new Random(42), quiet);
        controller.setupPlayers(3, false);

        int rounds = controller.playToTarget(50);

        assertTrue(rounds >= 1, "at least one round is played");
        assertTrue(GameController.targetReached(controller.scores, controller.players.size(), 50),
                "the match continues until the target is reached");
        int winner = GameController.winnerIndex(controller.scores, controller.players.size());
        assertTrue(controller.scores[winner] >= 50, "the winner is the player that reached the target");
    }
}
