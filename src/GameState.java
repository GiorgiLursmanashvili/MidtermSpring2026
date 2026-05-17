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
    ArrayList<ArrayList<String>> hands;
    ArrayList<String> playerNames;
    ArrayList<Boolean> humanPlayers;
    boolean quiet;
    Random random;
    Scanner scanner;

    GameState(String upCard, String calledColor, int direction, int currentPlayer,
              ArrayList<String> deck, ArrayList<String> discard,
              ArrayList<ArrayList<String>> hands, ArrayList<String> playerNames,
              ArrayList<Boolean> humanPlayers, boolean quiet, Random random, Scanner scanner) {
        this.upCard = upCard;
        this.calledColor = calledColor;
        this.direction = direction;
        this.currentPlayer = currentPlayer;
        this.deck = deck;
        this.discard = discard;
        this.hands = hands;
        this.playerNames = playerNames;
        this.humanPlayers = humanPlayers;
        this.quiet = quiet;
        this.random = random;
        this.scanner = scanner;
    }

    void next() {
        currentPlayer += direction;
        if (currentPlayer >= playerNames.size()) currentPlayer = 0;
        if (currentPlayer < 0) currentPlayer = playerNames.size() - 1;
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
