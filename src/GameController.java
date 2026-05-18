import java.util.ArrayList;
import java.util.Collections;
import java.util.Random;

public class GameController {
    ArrayList<String> playerNames = new ArrayList<String>();
    ArrayList<Boolean> humanPlayers = new ArrayList<Boolean>();
    ArrayList<ArrayList<String>> hands = new ArrayList<ArrayList<String>>();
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
        playerNames.clear();
        humanPlayers.clear();
        hands.clear();
        if (human) {
            playerNames.add("You");
            humanPlayers.add(Boolean.TRUE);
            hands.add(new ArrayList<String>());
        }
        for (int botNum = 1; botNum <= bots; botNum++) {
            playerNames.add("Bot" + botNum);
            humanPlayers.add(Boolean.FALSE);
            hands.add(new ArrayList<String>());
        }
    }

    void playGame() {
        constructDeck();
        Collections.shuffle(deck, random);
        dealCards();
        String startUpCard = flipFirstCard();
        int currentPlayer = random.nextInt(playerNames.size());

        GameState state = new GameState(startUpCard, "", 1, currentPlayer,
                deck, discard, hands, playerNames, humanPlayers, quiet, random, view.scanner);

        int guard = 0;
        while (guard < 3000) {
            guard++;
            String name = state.playerNames.get(state.currentPlayer);
            ArrayList<String> hand = state.hands.get(state.currentPlayer);

            view.displayUpCard(state.upCard, state.calledColor);
            view.displayHand(name, hand);

            int chosen = -1;
            if (state.humanPlayers.get(state.currentPlayer).booleanValue()) {
                chosen = view.askHuman(hand);
            } else {
                chosen = chooseBotCard(hand, state.upCard, state.calledColor);
            }

            if (chosen == -1) {
                String drawn = state.draw();
                hand.add(drawn);
                view.displayDraw(name, drawn);
                if (CardUtils.isLegal(drawn, state.upCard, state.calledColor)) {
                    if (!state.humanPlayers.get(state.currentPlayer).booleanValue()) {
                        chosen = hand.size() - 1;
                    } else {
                        if (view.askPlayDrawn(drawn)) {
                            chosen = hand.size() - 1;
                        }
                    }
                }
            }

            if (chosen >= 0) {
                if (chosen >= hand.size()) {
                    view.displayPenalty(name);
                    hand.add(state.draw());
                    state.next();
                    continue;
                }

                String card = hand.get(chosen);
                boolean ok = false;
                String cardColor = CardUtils.color(card);
                String upColor = CardUtils.color(state.upCard);
                String cardRank = CardUtils.rank(card);
                String upRank = CardUtils.rank(state.upCard);

                if (card.startsWith("W")) {
                    ok = true;
                } else if (cardColor.equals(upColor)) {
                    ok = true;
                } else if (!state.calledColor.equals("") && cardColor.equals(state.calledColor)) {
                    ok = true;
                } else if (cardRank.equals(upRank) && !cardRank.equals("NUMBER")) {
                    ok = true;
                } else if (cardRank.equals("NUMBER") && upRank.equals("NUMBER") && CardUtils.number(card) == CardUtils.number(state.upCard)) {
                    ok = true;
                }

                if (!ok) {
                    view.displayIllegalCard(name, card);
                    hand.add(state.draw());
                    state.next();
                    continue;
                }

                hand.remove(chosen);
                state.discard.add(state.upCard);
                state.upCard = card;
                state.calledColor = "";
                view.displayPlay(name, card);

                if (card.equals("W") || card.equals("W4")) {
                    if (state.humanPlayers.get(state.currentPlayer).booleanValue()) {
                        state.calledColor = view.askColor();
                    } else {
                        state.calledColor = chooseBotColor(hand);
                    }
                    view.displayCallColor(name, state.calledColor);
                }

                if (hand.size() == 1) {
                    view.displayUno(name);
                }

                if (hand.size() == 0) {
                    decideWinner(name, state);
                    return;
                }

                effectFor(CardUtils.rank(card), state).apply();
            } else {
                state.next();
            }
        }
        view.displayGameStopped();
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
        for (int playerIndex = 0; playerIndex < hands.size(); playerIndex++) {
            hands.get(playerIndex).clear();
        }
        for (int playerIndex = 0; playerIndex < playerNames.size(); playerIndex++) {
            for (int dealIndex = 0; dealIndex < 7; dealIndex++) {
                hands.get(playerIndex).add(draw());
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

    private void decideWinner(String name, GameState state) {
        int points = 0;
        for (int playerIndex = 0; playerIndex < state.hands.size(); playerIndex++) {
            if (playerIndex != state.currentPlayer) {
                for (int cardIndex = 0; cardIndex < state.hands.get(playerIndex).size(); cardIndex++) {
                    points += CardUtils.points(state.hands.get(playerIndex).get(cardIndex));
                }
            }
        }
        scores[state.currentPlayer] += points;
        view.displayWinner(name, points);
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
            boolean ok = false;
            if (card.startsWith("W")) ok = true;
            else if (CardUtils.color(card).equals(CardUtils.color(upCard))) ok = true;
            else if (!calledColor.equals("") && CardUtils.color(card).equals(calledColor)) ok = true;
            else if (CardUtils.rank(card).equals(CardUtils.rank(upCard)) && !CardUtils.rank(card).equals("NUMBER")) ok = true;
            else if (CardUtils.rank(card).equals("NUMBER") && CardUtils.rank(upCard).equals("NUMBER") && CardUtils.number(card) == CardUtils.number(upCard)) ok = true;
            if (CardUtils.rank(card).equals("DRAW_TWO") && ok) {
                return cardIndex;
            }
        }
        for (int cardIndex = 0; cardIndex < hand.size(); cardIndex++) {
            String card = hand.get(cardIndex);
            boolean ok = false;
            if (card.startsWith("W")) ok = true;
            else if (CardUtils.color(card).equals(CardUtils.color(upCard))) ok = true;
            else if (!calledColor.equals("") && CardUtils.color(card).equals(calledColor)) ok = true;
            else if (CardUtils.rank(card).equals(CardUtils.rank(upCard)) && !CardUtils.rank(card).equals("NUMBER")) ok = true;
            else if (CardUtils.rank(card).equals("NUMBER") && CardUtils.rank(upCard).equals("NUMBER") && CardUtils.number(card) == CardUtils.number(upCard)) ok = true;
            if (CardUtils.rank(card).equals("SKIP") && ok) {
                return cardIndex;
            }
        }
        for (int cardIndex = 0; cardIndex < hand.size(); cardIndex++) {
            String card = hand.get(cardIndex);
            boolean ok = false;
            if (card.startsWith("W")) ok = true;
            else if (CardUtils.color(card).equals(CardUtils.color(upCard))) ok = true;
            else if (!calledColor.equals("") && CardUtils.color(card).equals(calledColor)) ok = true;
            else if (CardUtils.rank(card).equals(CardUtils.rank(upCard)) && !CardUtils.rank(card).equals("NUMBER")) ok = true;
            else if (CardUtils.rank(card).equals("NUMBER") && CardUtils.rank(upCard).equals("NUMBER") && CardUtils.number(card) == CardUtils.number(upCard)) ok = true;
            if (CardUtils.rank(card).equals("NUMBER") && ok) {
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
