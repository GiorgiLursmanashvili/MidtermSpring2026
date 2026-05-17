public class DrawFourEffect implements CardEffect {
    private final GameState state;

    DrawFourEffect(GameState state) {
        this.state = state;
    }

    @Override
    public void apply() {
        state.next();
        for (int i = 0; i < 4; i++) {
            state.hands.get(state.currentPlayer).add(state.draw());
        }
        if (!state.quiet) {
            System.out.println(state.playerNames.get(state.currentPlayer) + " draws four.");
        }
        state.next();
    }
}
