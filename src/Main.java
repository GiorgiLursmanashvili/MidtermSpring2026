import java.util.ArrayList;
import java.util.Random;
import java.util.Scanner;

public class Main {
    static Random random = new Random();
    static Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        int bots = 3;
        int games = 1;
        boolean human = false;
        boolean quiet = false;
        long seed = System.currentTimeMillis();

        for (int argIndex = 0; argIndex < args.length; argIndex++) {
            if (args[argIndex].equals("--bots") && argIndex + 1 < args.length) {
                bots = Integer.parseInt(args[++argIndex]);
            } else if (args[argIndex].equals("--games") && argIndex + 1 < args.length) {
                games = Integer.parseInt(args[++argIndex]);
            } else if (args[argIndex].equals("--human")) {
                human = true;
            } else if (args[argIndex].equals("--quiet")) {
                quiet = true;
            } else if (args[argIndex].equals("--seed") && argIndex + 1 < args.length) {
                seed = Long.parseLong(args[++argIndex]);
            } else if (args[argIndex].equals("--self-test")) {
                selfTest();
                return;
            } else if (args[argIndex].equals("--help")) {
                System.out.println("Usage: scripts/run.sh [--bots N] [--games N] [--human] [--quiet] [--seed N]");
                return;
            }
        }

        random = new Random(seed);
        GameView view = new GameView(quiet, scanner);
        GameController controller = new GameController(quiet, random, view);
        controller.setupPlayers(bots, human);

        if (controller.playerNames.size() < 2 || controller.playerNames.size() > 4) {
            System.out.println("UNO needs 2 to 4 players.");
            return;
        }

        for (int gameNum = 1; gameNum <= games; gameNum++) {
            view.displayGameHeader(gameNum);
            controller.playGame();
        }

        view.displayFinalScores(controller.playerNames, controller.scores);
    }

    static void selfTest() {
        int passed = 0;
        if (CardUtils.color("R5").equals("R")) passed++; else fail("color R5");
        if (CardUtils.rank("G+2").equals("DRAW_TWO")) passed++; else fail("rank +2");
        if (CardUtils.points("W4") == 50) passed++; else fail("wild points");

        // IsLegal Behavior
        if (CardUtils.isLegal("GS", "RS", "")) passed++; else fail("rank match skip-on-skip");
        if (CardUtils.isLegal("R2", "R9", "")) passed++; else fail("same color");
        if (CardUtils.isLegal("G9", "R9", "")) passed++; else fail("same number");
        if (CardUtils.isLegal("B3", "W", "B")) passed++; else fail("called color");
        if (!CardUtils.isLegal("B3", "R9", "")) passed++; else fail("illegal mismatch");

        //chooseBotCard Behavior
        ArrayList<String> hPrio = new ArrayList<>();
        hPrio.add("G+2");
        hPrio.add("GS");
        hPrio.add("G1");
        if (GameController.chooseBotCard(hPrio, "G9", "") == 0) passed++; else fail("bot +2 before skip");

        ArrayList<String> hSkip = new ArrayList<>();
        hSkip.add("GS");
        hSkip.add("G1");
        hSkip.add("W");
        if (GameController.chooseBotCard(hSkip, "G9", "") == 0) passed++; else fail("bot skip before number");

        ArrayList<String> hNone = new ArrayList<>();
        hNone.add("B1");
        if (GameController.chooseBotCard(hNone, "R9", "") == -1) passed++; else fail("bot draws when no legal card");

        ArrayList<String> hRev = new ArrayList<>();
        hRev.add("GR");
        hRev.add("W");
        if (GameController.chooseBotCard(hRev, "RR", "") == 1) passed++; else fail("bot reverse bug");

        ArrayList<String> hTie = new ArrayList<>();
        hTie.add("R1");
        hTie.add("B1");
        if (GameController.chooseBotColor(hTie).equals("R")) passed++; else fail("bot color tie R wins");

        ArrayList<String> h = new ArrayList<String>();
        h.add("B3");
        h.add("R4");
        h.add("W");
        if (GameController.chooseBotCard(h, "R9", "") == 1) passed++; else fail("bot normal before wild");

        ArrayList<String> h2 = new ArrayList<String>();
        h2.add("B1");
        h2.add("B2");
        h2.add("R3");
        if (GameController.chooseBotColor(h2).equals("B")) passed++; else fail("bot color");

        // next behavior
        ArrayList<String> testPlayers = new ArrayList<>();
        testPlayers.add("The Deep");
        testPlayers.add("A-Train");
        testPlayers.add("Black Noir");
        GameState testState = new GameState("", "", 1, 2,
                new ArrayList<>(), new ArrayList<>(), new ArrayList<>(),
                testPlayers, new ArrayList<>(), true, random, scanner);
        testState.next();
        if (testState.currentPlayer == 0) passed++; else fail("next wraps around in clockwise");

        testState.currentPlayer = 0;
        testState.direction = -1;
        testState.next();
        if (testState.currentPlayer == 2) passed++; else fail("next wraps arount in counterclockwise");

        // points behavior
        if (CardUtils.points("R0")  == 0)  passed++; else fail("points R0 is 0");
        if (CardUtils.points("B7")  == 7)  passed++; else fail("points B7 is 7");
        if (CardUtils.points("GS")  == 20) passed++; else fail("points GS skip is 20");
        if (CardUtils.points("YR")  == 20) passed++; else fail("points YR reverse is 20");
        if (CardUtils.points("B+2") == 20) passed++; else fail("points B+2 is 20");
        if (CardUtils.points("W")   == 50) passed++; else fail("points W wild is 50");
        if (CardUtils.points("W4")  == 50) passed++; else fail("points W4 is 50");

        // numbers check
        if (CardUtils.number("R0") == 0)  passed++; else fail("number R0 is zero");
        if (CardUtils.number("GS") == -1) passed++; else fail("number non-card returns -1");

        System.out.println("Passed " + passed + " characterization checks.");
    }

    static void fail(String name) {
        throw new RuntimeException("Failed: " + name);
    }
}
