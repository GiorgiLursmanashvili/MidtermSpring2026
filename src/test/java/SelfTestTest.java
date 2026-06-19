import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Characterization tests ported from {@code Main.selfTest()} so the existing
 * checks run through the build tool ({@code mvn test}) without manual classpath
 * setup. The {@code --self-test} flag in {@code Main} is intentionally kept as
 * well, so no existing test is removed.
 */
class SelfTestTest {

    @Test
    void cardParsing() {
        assertEquals(Card.Color.R, Card.of("R5").color, "color R5");
        assertEquals(Card.Rank.DRAW_TWO, Card.of("G+2").rank, "rank +2");
        assertEquals(50, Card.of("W4").points(), "wild points");
    }

    @Test
    void isLegalBehavior() {
        assertTrue(Card.of("GS").isLegal(Card.of("RS"), ""), "rank match skip-on-skip");
        assertTrue(Card.of("R2").isLegal(Card.of("R9"), ""), "same color");
        assertTrue(Card.of("G9").isLegal(Card.of("R9"), ""), "same number");
        assertTrue(Card.of("B3").isLegal(Card.of("W"), "B"), "called color");
        assertFalse(Card.of("B3").isLegal(Card.of("R9"), ""), "illegal mismatch");
    }

    @Test
    void chooseBotCardPriority() {
        ArrayList<Card> hPrio = new ArrayList<>();
        hPrio.add(Card.of("G+2"));
        hPrio.add(Card.of("GS"));
        hPrio.add(Card.of("G1"));
        assertEquals(0, GameController.chooseBotCard(hPrio, Card.of("G9"), ""), "bot +2 before skip");

        ArrayList<Card> hSkip = new ArrayList<>();
        hSkip.add(Card.of("GS"));
        hSkip.add(Card.of("G1"));
        hSkip.add(Card.of("W"));
        assertEquals(0, GameController.chooseBotCard(hSkip, Card.of("G9"), ""), "bot skip before number");

        ArrayList<Card> hNone = new ArrayList<>();
        hNone.add(Card.of("B1"));
        assertEquals(-1, GameController.chooseBotCard(hNone, Card.of("R9"), ""), "bot draws when no legal card");

        ArrayList<Card> hRev = new ArrayList<>();
        hRev.add(Card.of("GR"));
        hRev.add(Card.of("W"));
        assertEquals(1, GameController.chooseBotCard(hRev, Card.of("RR"), ""), "bot reverse bug");

        ArrayList<Card> hNormal = new ArrayList<>();
        hNormal.add(Card.of("B3"));
        hNormal.add(Card.of("R4"));
        hNormal.add(Card.of("W"));
        assertEquals(1, GameController.chooseBotCard(hNormal, Card.of("R9"), ""), "bot normal before wild");
    }

    @Test
    void chooseBotColorBehavior() {
        ArrayList<Card> hTie = new ArrayList<>();
        hTie.add(Card.of("R1"));
        hTie.add(Card.of("B1"));
        assertEquals("R", GameController.chooseBotColor(hTie), "bot color tie R wins");

        ArrayList<Card> hBlue = new ArrayList<>();
        hBlue.add(Card.of("B1"));
        hBlue.add(Card.of("B2"));
        hBlue.add(Card.of("R3"));
        assertEquals("B", GameController.chooseBotColor(hBlue), "bot color");
    }

    @Test
    void turnRotation() {
        Random random = new Random(1);
        ArrayList<Player> testPlayers = new ArrayList<>();
        testPlayers.add(new Player("The Deep", false));
        testPlayers.add(new Player("A-Train", false));
        testPlayers.add(new Player("Black Noir", false));
        GameState testState = new GameState(Card.of("R0"), "", 1, 2,
                new ArrayList<>(), new ArrayList<>(), testPlayers, true, random);
        testState.next();
        assertEquals(0, testState.currentPlayer, "next wraps around clockwise");

        testState.currentPlayer = 0;
        testState.direction = -1;
        testState.next();
        assertEquals(2, testState.currentPlayer, "next wraps around counterclockwise");
    }

    @Test
    void pointsBehavior() {
        assertEquals(0, Card.of("R0").points(), "points R0 is 0");
        assertEquals(7, Card.of("B7").points(), "points B7 is 7");
        assertEquals(20, Card.of("GS").points(), "points GS skip is 20");
        assertEquals(20, Card.of("YR").points(), "points YR reverse is 20");
        assertEquals(20, Card.of("B+2").points(), "points B+2 is 20");
        assertEquals(50, Card.of("W").points(), "points W wild is 50");
        assertEquals(50, Card.of("W4").points(), "points W4 is 50");
    }

    @Test
    void numberBehavior() {
        assertEquals(0, Card.of("R0").number, "number R0 is zero");
        assertEquals(-1, Card.of("GS").number, "number non-number card returns -1");
    }
}
