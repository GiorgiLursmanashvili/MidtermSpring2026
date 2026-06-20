import java.util.ArrayList;
import java.util.Collections;
import java.util.Random;
import java.util.logging.Level;
import java.util.logging.Logger;

public class GameController {
    private static final Logger logger = Logger.getLogger(GameController.class.getName());

    ArrayList<Player> players = new ArrayList<Player>();
    ArrayList<Card> deck = new ArrayList<Card>();
    ArrayList<Card> discard = new ArrayList<Card>();
    int[] scores = new int[10];

    private final GameView view;
    private final boolean quiet;
    private final Random random;

    GameController(boolean quiet, Random random, GameView view) {
        this.quiet = quiet;
        this.random = random;
        this.view = view;
    }

    void setupPlayers(int bots, boolean human) {
        players.clear();
        if (human) {
            players.add(new Player("You", true));
        }
        for (int botNum = 1; botNum <= bots; botNum++) {
            players.add(new Player("Bot" + botNum, false));
        }
    }

    void playGame() {
        constructDeck();
        Collections.shuffle(deck, random);
        dealCards();
        Card startUpCard = flipFirstCard();
        int currentPlayer = random.nextInt(players.size());

        logger.log(Level.INFO, "Game start: players={0}, firstUpCard={1}, startingPlayer={2}",
                new Object[]{players.size(), startUpCard, players.get(currentPlayer).name});

        GameState state = new GameState(startUpCard, "", 1, currentPlayer,
                deck, discard, players, quiet, random);

        int guard = 0;
        while (guard < 3000) {
            guard++;
            if (runTurn(state)) return;
        }
        view.displayGameStopped();
        logger.warning("Game end: stopped at safety limit without a winner");
    }

    private boolean runTurn(GameState state) {
        Player player = state.players.get(state.currentPlayer);
        logger.log(Level.FINE, "Player turn: {0} (hand size {1})",
                new Object[]{player.name, player.hand.size()});
        view.displayUpCard(state.upCard.toString(), state.calledColor);
        view.displayHand(player.name, player.hand);

        int chosen = player.isHuman
                ? view.askHuman(player.hand, state.upCard, state.calledColor)
                : chooseBotCard(player.hand, state.upCard, state.calledColor);

        if (chosen == -1) {
            Card drawn = state.draw();
            player.hand.add(drawn);
            view.displayDraw(player.name, drawn.toString());
            logger.log(Level.FINE, "Card drawn: {0} drew {1}",
                    new Object[]{player.name, drawn});
            if (drawn.isLegal(state.upCard, state.calledColor)) {
                if (!player.isHuman) {
                    chosen = player.hand.size() - 1;
                } else if (view.askPlayDrawn(drawn.toString())) {
                    chosen = player.hand.size() - 1;
                }
            }
        }

        if (chosen >= 0) {
            return executePlay(chosen, player, state);
        }
        state.next();
        return false;
    }

    private boolean executePlay(int chosen, Player player, GameState state) {
        if (chosen >= player.hand.size()) {
            view.displayPenalty(player.name);
            player.hand.add(state.draw());
            state.next();
            return false;
        }

        Card card = player.hand.get(chosen);
        if (!card.isLegal(state.upCard, state.calledColor)) {
            view.displayIllegalCard(player.name, card.toString());
            player.hand.add(state.draw());
            state.next();
            return false;
        }

        player.hand.remove(chosen);
        state.discard.add(state.upCard);
        state.upCard = card;
        state.calledColor = "";
        view.displayPlay(player.name, card.toString());
        logger.log(Level.FINE, "Card played: {0} played {1}",
                new Object[]{player.name, card});

        if (card.isWild()) {
            state.calledColor = player.isHuman ? view.askColor() : chooseBotColor(player.hand);
            view.displayCallColor(player.name, state.calledColor);
        }

        if (player.hand.size() == 1) {
            view.displayUno(player.name);
        }

        if (player.hand.size() == 0) {
            int points = calculatePoints(state);
            scores[state.currentPlayer] += points;
            view.displayWinner(player.name, points);
            logger.log(Level.INFO, "Game end: winner={0}, points={1}",
                    new Object[]{player.name, points});
            return true;
        }

        card.createEffect(state).apply();
        return false;
    }

    private int calculatePoints(GameState state) {
        int points = 0;
        for (int playerIndex = 0; playerIndex < state.players.size(); playerIndex++) {
            if (playerIndex != state.currentPlayer) {
                for (Card card : state.players.get(playerIndex).hand) {
                    points += card.points();
                }
            }
        }
        return points;
    }

    private Card flipFirstCard() {
        Card upCard = draw();
        while (upCard.isWild()) {
            discard.add(upCard);
            upCard = draw();
        }
        return upCard;
    }

    private void dealCards() {
        discard.clear();
        for (Player player : players) {
            player.hand.clear();
        }
        for (Player player : players) {
            for (int dealIndex = 0; dealIndex < 7; dealIndex++) {
                player.hand.add(draw());
            }
        }
    }

    private void constructDeck() {
        deck.clear();
        Card.Color[] colors = {Card.Color.R, Card.Color.Y, Card.Color.G, Card.Color.B};
        for (Card.Color color : colors) {
            deck.add(new Card(color, Card.Rank.NUMBER, 0));
            for (int cardNumber = 1; cardNumber <= 9; cardNumber++) {
                deck.add(new Card(color, Card.Rank.NUMBER, cardNumber));
                deck.add(new Card(color, Card.Rank.NUMBER, cardNumber));
            }
            deck.add(new Card(color, Card.Rank.SKIP, -1));
            deck.add(new Card(color, Card.Rank.SKIP, -1));
            deck.add(new Card(color, Card.Rank.REVERSE, -1));
            deck.add(new Card(color, Card.Rank.REVERSE, -1));
            deck.add(new Card(color, Card.Rank.DRAW_TWO, -1));
            deck.add(new Card(color, Card.Rank.DRAW_TWO, -1));
        }
        for (int wildIndex = 0; wildIndex < 4; wildIndex++) {
            deck.add(new Card(Card.Color.NONE, Card.Rank.WILD, -1));
            deck.add(new Card(Card.Color.NONE, Card.Rank.WILD_DRAW_FOUR, -1));
        }
    }

    private Card draw() {
        if (deck.size() == 0) {
            deck.addAll(discard);
            discard.clear();
            Collections.shuffle(deck, random);
        }
        if (deck.size() == 0) return Card.of("W");
        return deck.remove(0);
    }

    static int chooseBotCard(ArrayList<Card> hand, Card upCard, String calledColor) {
        for (int cardIndex = 0; cardIndex < hand.size(); cardIndex++) {
            Card card = hand.get(cardIndex);
            if (card.rank == Card.Rank.DRAW_TWO && card.isLegal(upCard, calledColor)) {
                return cardIndex;
            }
        }
        for (int cardIndex = 0; cardIndex < hand.size(); cardIndex++) {
            Card card = hand.get(cardIndex);
            if (card.rank == Card.Rank.SKIP && card.isLegal(upCard, calledColor)) {
                return cardIndex;
            }
        }
        for (int cardIndex = 0; cardIndex < hand.size(); cardIndex++) {
            Card card = hand.get(cardIndex);
            if (card.rank == Card.Rank.NUMBER && card.isLegal(upCard, calledColor)) {
                return cardIndex;
            }
        }
        for (int cardIndex = 0; cardIndex < hand.size(); cardIndex++) {
            Card card = hand.get(cardIndex);
            if (card.isWild() && card.isLegal(upCard, calledColor)) {
                return cardIndex;
            }
        }
        return -1;
    }

    static String chooseBotColor(ArrayList<Card> hand) {
        int redCount = 0;
        int yellowCount = 0;
        int greenCount = 0;
        int blueCount = 0;
        for (Card card : hand) {
            if (card.color == Card.Color.R)      redCount++;
            else if (card.color == Card.Color.Y) yellowCount++;
            else if (card.color == Card.Color.G) greenCount++;
            else if (card.color == Card.Color.B) blueCount++;
        }
        if (redCount >= yellowCount && redCount >= greenCount && redCount >= blueCount) return "R";
        else if (yellowCount >= redCount && yellowCount >= greenCount && yellowCount >= blueCount) return "Y";
        else if (greenCount >= redCount && greenCount >= yellowCount && greenCount >= blueCount) return "G";
        else return "B";
    }
}
