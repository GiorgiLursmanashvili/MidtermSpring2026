import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.Scanner;
import java.util.logging.Level;
import java.util.logging.LogManager;
import java.util.logging.Logger;

import persistence.GameResult;
import persistence.GameResultRepository;
import persistence.JpaGameResultRepository;

public class Main {
    private static final Logger logger = Logger.getLogger(Main.class.getName());
    static Random random = new Random();
    static Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        // Let Byte Buddy (used by Hibernate) run on JDKs newer than it knows.
        System.setProperty("net.bytebuddy.experimental", "true");
        configureLogging();
        int bots = 3;
        int games = 1;
        int target = 0;
        boolean human = false;
        boolean quiet = false;
        boolean report = false;
        long seed = System.currentTimeMillis();

        for (int argIndex = 0; argIndex < args.length; argIndex++) {
            if (args[argIndex].equals("--bots") && argIndex + 1 < args.length) {
                bots = Integer.parseInt(args[++argIndex]);
            } else if (args[argIndex].equals("--games") && argIndex + 1 < args.length) {
                games = Integer.parseInt(args[++argIndex]);
            } else if (args[argIndex].equals("--target") && argIndex + 1 < args.length) {
                target = Integer.parseInt(args[++argIndex]);
            } else if (args[argIndex].equals("--human")) {
                human = true;
            } else if (args[argIndex].equals("--quiet")) {
                quiet = true;
            } else if (args[argIndex].equals("--seed") && argIndex + 1 < args.length) {
                seed = Long.parseLong(args[++argIndex]);
            } else if (args[argIndex].equals("--report")) {
                report = true;
            } else if (args[argIndex].equals("--self-test")) {
                selfTest();
                return;
            } else if (args[argIndex].equals("--help")) {
                System.out.println("Usage: scripts/run.sh [--bots N] [--games N] [--target N] "
                        + "[--human] [--quiet] [--seed N] [--report]");
                System.out.println("  --target N  play rounds until a player reaches N points "
                        + "(overrides --games)");
                return;
            }
        }

        if (report) {
            printReport();
            return;
        }

        random = new Random(seed);
        GameView view = new GameView(quiet, scanner);
        GameController controller = new GameController(quiet, random, view);
        controller.setupPlayers(bots, human);

        if (controller.players.size() < 2 || controller.players.size() > 4) {
            System.out.println("UNO needs 2 to 4 players.");
            logger.warning("Invalid input: player count must be 2 to 4");
            return;
        }

        logger.log(Level.INFO, "Session start: games={0}, target={1}, players={2}, human={3}, seed={4}",
                new Object[]{games, target, controller.players.size(), human, seed});

        int rounds;
        if (target > 0) {
            rounds = controller.playToTarget(target);
            int winner = GameController.winnerIndex(controller.scores, controller.players.size());
            view.displayMatchWinner(controller.players.get(winner).name,
                    controller.scores[winner], target);
        } else {
            for (int gameNum = 1; gameNum <= games; gameNum++) {
                view.displayGameHeader(gameNum);
                controller.playGame();
            }
            rounds = games;
        }

        view.displayFinalScores(controller.players, controller.scores);
        persistSession(controller, rounds);
        logger.info("Session end: all games complete");
    }

    /** Saves the finished session (players, scores, rounds, winner, timestamp).
     *  Persistence failures are logged but never crash the game. */
    private static void persistSession(GameController controller, int rounds) {
        List<GameResult.PlayerScore> scores = new ArrayList<>();
        String winnerName = null;
        int bestScore = Integer.MIN_VALUE;
        for (int i = 0; i < controller.players.size(); i++) {
            String name = controller.players.get(i).name;
            int score = controller.scores[i];
            scores.add(new GameResult.PlayerScore(name, score));
            if (score > bestScore) {
                bestScore = score;
                winnerName = name;
            }
        }
        // A real winner always scores points; an all-zero session had no winner.
        if (bestScore <= 0) {
            winnerName = null;
        }

        GameResult result = new GameResult(Instant.now(), rounds, scores, winnerName);
        ensureDataDir();
        try (JpaGameResultRepository repository = new JpaGameResultRepository()) {
            repository.save(result);
            logger.log(Level.INFO, "Saved game result: winner={0}, rounds={1}",
                    new Object[]{winnerName, rounds});
        } catch (RuntimeException e) {
            logger.log(Level.WARNING, "Could not save game result", e);
        }
    }

    private static void ensureDataDir() {
        new File("target/uno-db").mkdirs();
    }

    /** Prints the three game-history reports: recent games, win counts, and
     *  highest scores. Player-facing output stays on stdout. */
    private static void printReport() {
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")
                .withZone(ZoneId.systemDefault());
        ensureDataDir();
        try (JpaGameResultRepository repository = new JpaGameResultRepository()) {
            System.out.println("=== Recent games ===");
            List<GameResultRepository.GameSummary> recent = repository.recentGames(10);
            if (recent.isEmpty()) {
                System.out.println("(no games recorded yet)");
            } else {
                for (GameResultRepository.GameSummary g : recent) {
                    System.out.println(fmt.format(g.playedAt()) + "  rounds=" + g.rounds()
                            + "  winner=" + g.winner() + "  players=" + g.playerCount());
                }
            }

            System.out.println("\n=== Player win counts ===");
            List<GameResultRepository.PlayerWins> wins = repository.winCounts();
            if (wins.isEmpty()) {
                System.out.println("(none yet)");
            } else {
                for (GameResultRepository.PlayerWins w : wins) {
                    System.out.println(w.name() + ": " + w.wins());
                }
            }

            System.out.println("\n=== Highest scores ===");
            List<GameResultRepository.HighScore> high = repository.highestScores(10);
            if (high.isEmpty()) {
                System.out.println("(none yet)");
            } else {
                for (GameResultRepository.HighScore h : high) {
                    System.out.println(h.name() + ": " + h.score()
                            + "  (" + fmt.format(h.playedAt()) + ")");
                }
            }
        } catch (RuntimeException e) {
            logger.log(Level.WARNING, "Could not read game history", e);
            System.out.println("No game history available.");
        }
    }

    private static void configureLogging() {
        try (InputStream cfg = Main.class.getResourceAsStream("/logging.properties")) {
            if (cfg != null) {
                LogManager.getLogManager().readConfiguration(cfg);
            }
        } catch (IOException e) {
            // Fall back to the default java.util.logging configuration.
        }
    }

    static void selfTest() {
        int passed = 0;
        if (Card.of("R5").color == Card.Color.R) passed++; else fail("color R5");
        if (Card.of("G+2").rank == Card.Rank.DRAW_TWO) passed++; else fail("rank +2");
        if (Card.of("W4").points() == 50) passed++; else fail("wild points");

        // IsLegal Behavior
        if (Card.of("GS").isLegal(Card.of("RS"), "")) passed++; else fail("rank match skip-on-skip");
        if (Card.of("R2").isLegal(Card.of("R9"), "")) passed++; else fail("same color");
        if (Card.of("G9").isLegal(Card.of("R9"), "")) passed++; else fail("same number");
        if (Card.of("B3").isLegal(Card.of("W"), "B")) passed++; else fail("called color");
        if (!Card.of("B3").isLegal(Card.of("R9"), "")) passed++; else fail("illegal mismatch");

        // chooseBotCard Behavior
        ArrayList<Card> hPrio = new ArrayList<Card>();
        hPrio.add(Card.of("G+2"));
        hPrio.add(Card.of("GS"));
        hPrio.add(Card.of("G1"));
        if (GameController.chooseBotCard(hPrio, Card.of("G9"), "") == 0) passed++; else fail("bot +2 before skip");

        ArrayList<Card> hSkip = new ArrayList<Card>();
        hSkip.add(Card.of("GS"));
        hSkip.add(Card.of("G1"));
        hSkip.add(Card.of("W"));
        if (GameController.chooseBotCard(hSkip, Card.of("G9"), "") == 0) passed++; else fail("bot skip before number");

        ArrayList<Card> hNone = new ArrayList<Card>();
        hNone.add(Card.of("B1"));
        if (GameController.chooseBotCard(hNone, Card.of("R9"), "") == -1) passed++; else fail("bot draws when no legal card");

        ArrayList<Card> hRev = new ArrayList<Card>();
        hRev.add(Card.of("GR"));
        hRev.add(Card.of("W"));
        if (GameController.chooseBotCard(hRev, Card.of("RR"), "") == 1) passed++; else fail("bot reverse bug");

        ArrayList<Card> hTie = new ArrayList<Card>();
        hTie.add(Card.of("R1"));
        hTie.add(Card.of("B1"));
        if (GameController.chooseBotColor(hTie).equals("R")) passed++; else fail("bot color tie R wins");

        ArrayList<Card> h = new ArrayList<Card>();
        h.add(Card.of("B3"));
        h.add(Card.of("R4"));
        h.add(Card.of("W"));
        if (GameController.chooseBotCard(h, Card.of("R9"), "") == 1) passed++; else fail("bot normal before wild");

        ArrayList<Card> h2 = new ArrayList<Card>();
        h2.add(Card.of("B1"));
        h2.add(Card.of("B2"));
        h2.add(Card.of("R3"));
        if (GameController.chooseBotColor(h2).equals("B")) passed++; else fail("bot color");

        // next behavior
        ArrayList<Player> testPlayers = new ArrayList<Player>();
        testPlayers.add(new Player("The Deep", false));
        testPlayers.add(new Player("A-Train", false));
        testPlayers.add(new Player("Black Noir", false));
        GameState testState = new GameState(Card.of("R0"), "", 1, 2,
                new ArrayList<Card>(), new ArrayList<Card>(), testPlayers, true, random);
        testState.next();
        if (testState.currentPlayer == 0) passed++; else fail("next wraps around in clockwise");

        testState.currentPlayer = 0;
        testState.direction = -1;
        testState.next();
        if (testState.currentPlayer == 2) passed++; else fail("next wraps arount in counterclockwise");

        // points behavior
        if (Card.of("R0").points()  == 0)  passed++; else fail("points R0 is 0");
        if (Card.of("B7").points()  == 7)  passed++; else fail("points B7 is 7");
        if (Card.of("GS").points()  == 20) passed++; else fail("points GS skip is 20");
        if (Card.of("YR").points()  == 20) passed++; else fail("points YR reverse is 20");
        if (Card.of("B+2").points() == 20) passed++; else fail("points B+2 is 20");
        if (Card.of("W").points()   == 50) passed++; else fail("points W wild is 50");
        if (Card.of("W4").points()  == 50) passed++; else fail("points W4 is 50");

        // numbers check
        if (Card.of("R0").number == 0)  passed++; else fail("number R0 is zero");
        if (Card.of("GS").number == -1) passed++; else fail("number non-number card returns -1");

        System.out.println("Passed " + passed + " characterization checks.");
    }

    static void fail(String name) {
        throw new RuntimeException("Failed: " + name);
    }
}
