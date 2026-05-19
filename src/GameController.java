import java.util.ArrayList;
import java.util.Collections;
import java.util.Random;

public class GameController {
    ArrayList<Player> players = new ArrayList<Player>();
    ArrayList<String> deck = new ArrayList<String>();
    ArrayList<String> discard = new ArrayList<String>();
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
        String startUpCard = flipFirstCard();
        int currentPlayer = random.nextInt(players.size());

        GameState state = new GameState(startUpCard, "", 1, currentPlayer,
                deck, discard, players, quiet, random, view.scanner);

        int guard = 0;
        while (guard < 3000) {
            guard++;
            Player player = state.players.get(state.currentPlayer);

            view.displayUpCard(state.upCard, state.calledColor);
            view.displayHand(player.name, player.hand);

            int chosen = -1;
            if (player.isHuman) {
                chosen = view.askHuman(player.hand, state.upCard, state.calledColor);
            } else {
                chosen = chooseBotCard(player.hand, state.upCard, state.calledColor);
            }

            if (chosen == -1) {
                String drawn = state.draw();
                player.hand.add(drawn);
                view.displayDraw(player.name, drawn);
                if (CardUtils.isLegal(drawn, state.upCard, state.calledColor)) {
                    if (!player.isHuman) {
                        chosen = player.hand.size() - 1;
                    } else {
                        if (view.askPlayDrawn(drawn)) {
                            chosen = player.hand.size() - 1;
                        }
                    }
                }
            }

            if (chosen >= 0) {
                if (chosen >= player.hand.size()) {
                    view.displayPenalty(player.name);
                    player.hand.add(state.draw());
                    state.next();
                    continue;
                }

                String card = player.hand.get(chosen);

                if (!CardUtils.isLegal(card, state.upCard, state.calledColor)) {
                    view.displayIllegalCard(player.name, card);
                    player.hand.add(state.draw());
                    state.next();
                    continue;
                }

                player.hand.remove(chosen);
                state.discard.add(state.upCard);
                state.upCard = card;
                state.calledColor = "";
                view.displayPlay(player.name, card);

                if (card.equals("W") || card.equals("W4")) {
                    if (player.isHuman) {
                        state.calledColor = view.askColor();
                    } else {
                        state.calledColor = chooseBotColor(player.hand);
                    }
                    view.displayCallColor(player.name, state.calledColor);
                }

                if (player.hand.size() == 1) {
                    view.displayUno(player.name);
                }

                if (player.hand.size() == 0) {
                    int points = calculatePoints(state);
                    scores[state.currentPlayer] += points;
                    view.displayWinner(player.name, points);
                    return;
                }

                effectFor(CardUtils.rank(card), state).apply();
            } else {
                state.next();
            }
        }
        view.displayGameStopped();
    }

    private int calculatePoints(GameState state) {
        int points = 0;
        for (int playerIndex = 0; playerIndex < state.players.size(); playerIndex++) {
            if (playerIndex != state.currentPlayer) {
                for (String card : state.players.get(playerIndex).hand) {
                    points += CardUtils.points(card);
                }
            }
        }
        return points;
    }

    private String flipFirstCard() {
        String upCard = draw();
        while (upCard.startsWith("W")) {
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
        String[] colors = {"R", "Y", "G", "B"};
        for (int colorIndex = 0; colorIndex < colors.length; colorIndex++) {
            deck.add(colors[colorIndex] + "0");
            for (int cardNumber = 1; cardNumber <= 9; cardNumber++) {
                deck.add(colors[colorIndex] + cardNumber);
                deck.add(colors[colorIndex] + cardNumber);
            }
            deck.add(colors[colorIndex] + "S");
            deck.add(colors[colorIndex] + "S");
            deck.add(colors[colorIndex] + "R");
            deck.add(colors[colorIndex] + "R");
            deck.add(colors[colorIndex] + "+2");
            deck.add(colors[colorIndex] + "+2");
        }
        for (int wildIndex = 0; wildIndex < 4; wildIndex++) {
            deck.add("W");
            deck.add("W4");
        }
    }

    private String draw() {
        if (deck.size() == 0) {
            deck.addAll(discard);
            discard.clear();
            Collections.shuffle(deck, random);
        }
        if (deck.size() == 0) return "W";
        return deck.remove(0);
    }

    private CardEffect effectFor(String rank, GameState state) {
        switch (rank) {
            case "SKIP":           return new SkipEffect(state);
            case "REVERSE":        return new ReverseEffect(state);
            case "DRAW_TWO":       return new DrawTwoEffect(state);
            case "WILD_DRAW_FOUR": return new DrawFourEffect(state);
            default:               return new NumberEffect(state);
        }
    }

    static int chooseBotCard(ArrayList<String> hand, String upCard, String calledColor) {
        for (int cardIndex = 0; cardIndex < hand.size(); cardIndex++) {
            String card = hand.get(cardIndex);
            if (CardUtils.rank(card).equals("DRAW_TWO") && CardUtils.isLegal(card, upCard, calledColor)) {
                return cardIndex;
            }
        }
        for (int cardIndex = 0; cardIndex < hand.size(); cardIndex++) {
            String card = hand.get(cardIndex);
            if (CardUtils.rank(card).equals("SKIP") && CardUtils.isLegal(card, upCard, calledColor)) {
                return cardIndex;
            }
        }
        for (int cardIndex = 0; cardIndex < hand.size(); cardIndex++) {
            String card = hand.get(cardIndex);
            if (CardUtils.rank(card).equals("NUMBER") && CardUtils.isLegal(card, upCard, calledColor)) {
                return cardIndex;
            }
        }
        for (int cardIndex = 0; cardIndex < hand.size(); cardIndex++) {
            if (hand.get(cardIndex).startsWith("W")) {
                return cardIndex;
            }
        }
        return -1;
    }

    static String chooseBotColor(ArrayList<String> hand) {
        int redCount = 0;
        int yellowCount = 0;
        int greenCount = 0;
        int blueCount = 0;
        for (int cardIndex = 0; cardIndex < hand.size(); cardIndex++) {
            String cardColor = CardUtils.color(hand.get(cardIndex));
            if (cardColor.equals("R")) {
                redCount++;
            } else if (cardColor.equals("Y")) {
                yellowCount++;
            } else if (cardColor.equals("G")) {
                greenCount++;
            } else if (cardColor.equals("B")) {
                blueCount++;
            }
        }
        if (redCount >= yellowCount && redCount >= greenCount && redCount >= blueCount) return "R";
        else if (yellowCount >= redCount && yellowCount >= greenCount && yellowCount >= blueCount) return "Y";
        else if (greenCount >= redCount && greenCount >= yellowCount && greenCount >= blueCount) return "G";
        else return "B";
    }
}
