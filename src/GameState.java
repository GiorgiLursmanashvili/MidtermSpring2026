import java.util.ArrayList;
import java.util.Collections;
import java.util.Random;
import java.util.Scanner;

public class GameState {
    String upCard;
    String calledColor;
    int direction;
    int currentPlayer;
    ArrayList<String> deck;
    ArrayList<String> discard;
    ArrayList<Player> players;
    boolean quiet;
    Random random;
    Scanner scanner;

    GameState(String upCard, String calledColor, int direction, int currentPlayer,
              ArrayList<String> deck, ArrayList<String> discard,
              ArrayList<Player> players, boolean quiet, Random random, Scanner scanner) {
        this.upCard = upCard;
        this.calledColor = calledColor;
        this.direction = direction;
        this.currentPlayer = currentPlayer;
        this.deck = deck;
        this.discard = discard;
        this.players = players;
        this.quiet = quiet;
        this.random = random;
        this.scanner = scanner;
    }

    void next() {
        currentPlayer += direction;
        if (currentPlayer >= players.size()) currentPlayer = 0;
        if (currentPlayer < 0) currentPlayer = players.size() - 1;
    }

    String draw() {
        if (deck.isEmpty()) {
            deck.addAll(discard);
            discard.clear();
            Collections.shuffle(deck, random);
        }
        if (deck.isEmpty()) return "W";
        return deck.remove(0);
    }
}
