public class DrawTwoEffect implements CardEffect {
    private final GameState state;

    DrawTwoEffect(GameState state) {
        this.state = state;
    }

    @Override
    public void apply() {
        state.next();
        state.hands.get(state.currentPlayer).add(state.draw());
        state.hands.get(state.currentPlayer).add(state.draw());
        if (!state.quiet) {
            System.out.println(state.playerNames.get(state.currentPlayer) + " draws two.");
        }
        state.next();
    }
}
