import java.util.ArrayList;
import java.util.Scanner;
import java.util.logging.Level;
import java.util.logging.Logger;

public class GameView {
    private static final Logger logger = Logger.getLogger(GameView.class.getName());

    private final boolean quiet;
    final Scanner scanner;

    GameView(boolean quiet, Scanner scanner) {
        this.quiet = quiet;
        this.scanner = scanner;
    }

    void displayGameHeader(int game) {
        if (!quiet) System.out.println("\n=== Game " + game + " ===");
    }

    void displayUpCard(String upCard, String calledColor) {
        if (!quiet) {
            System.out.println("\nUp card: " + upCard + (calledColor.equals("") ? "" : " called " + calledColor));
        }
    }

    void displayHand(String name, ArrayList<Card> hand) {
        if (!quiet) System.out.println(name + " hand: " + join(hand));
    }

    void displayDraw(String name, String card) {
        if (!quiet) System.out.println(name + " draws " + card);
    }

    void displayPlay(String name, String card) {
        if (!quiet) System.out.println(name + " plays " + card);
    }

    void displayCallColor(String name, String color) {
        if (!quiet) System.out.println(name + " calls " + color);
    }

    void displayUno(String name) {
        if (!quiet) System.out.println(name + " says UNO!");
    }

    void displayMissedUno(String name) {
        if (!quiet) System.out.println(name + " forgot to call UNO and draws two penalty cards.");
    }

    void displayMatchWinner(String name, int score, int target) {
        System.out.println("\n" + name + " reaches " + score + " points and wins the match (target "
                + target + ").");
    }

    void displayWinner(String name, int points) {
        if (!quiet) System.out.println(name + " wins and scores " + points);
    }

    void displayPenalty(String name) {
        if (!quiet) System.out.println(name + " selected an invalid index and draws a penalty card.");
    }

    void displayIllegalCard(String name, String card) {
        if (!quiet) System.out.println(name + " tried illegal card " + card + " and draws a penalty card.");
    }

    void displayGameStopped() {
        if (!quiet) System.out.println("Game stopped at safety limit.");
    }

    void displayFinalScores(ArrayList<Player> players, int[] scores) {
        System.out.println("\nFinal scores:");
        for (int playerIndex = 0; playerIndex < players.size(); playerIndex++) {
            System.out.println(players.get(playerIndex).name + ": " + scores[playerIndex]);
        }
    }

    int askHuman(ArrayList<Card> hand, Card upCard, String calledColor) {
        while (true) {
            System.out.print("Choose card index/code or draw: ");
            String input = scanner.nextLine().trim().toUpperCase();
            if (input.equals("DRAW")) return -1;
            try {
                int index = Integer.parseInt(input);
                if (index >= 0 && index < hand.size()) return index;
            } catch (Exception ignored) {
            }
            for (int cardIndex = 0; cardIndex < hand.size(); cardIndex++) {
                if (hand.get(cardIndex).toString().equals(input)) {
                    if (hand.get(cardIndex).isLegal(upCard, calledColor)) {
                        return cardIndex;
                    }
                    System.out.println("That card is not legal.");
                    logger.log(Level.WARNING, "Invalid input: illegal card {0}", input);
                }
            }
            System.out.println("Card not found.");
            logger.log(Level.WARNING, "Invalid input: unrecognized entry {0}", input);
        }
    }

    boolean askUno() {
        System.out.print("You have one card left. Call UNO? y/n: ");
        String answer = scanner.nextLine();
        return answer.equalsIgnoreCase("y") || answer.equalsIgnoreCase("yes");
    }

    boolean askPlayDrawn(String drawn) {
        System.out.print("Play drawn card " + drawn + "? y/n: ");
        String answer = scanner.nextLine();
        return answer.equalsIgnoreCase("y") || answer.equalsIgnoreCase("yes");
    }

    String askColor() {
        while (true) {
            System.out.print("Call color R/Y/G/B: ");
            String input = scanner.nextLine().trim().toUpperCase();
            if (input.equals("R")) return "R";
            if (input.equals("Y")) return "Y";
            if (input.equals("G")) return "G";
            if (input.equals("B")) return "B";
            System.out.println("Bad color.");
            logger.log(Level.WARNING, "Invalid input: bad color {0}", input);
        }
    }

    private String join(ArrayList<Card> cards) {
        String out = "";
        for (int cardIndex = 0; cardIndex < cards.size(); cardIndex++) {
            out += cardIndex + ":" + cards.get(cardIndex);
            if (cardIndex < cards.size() - 1) out += " ";
        }
        return out;
    }
}
