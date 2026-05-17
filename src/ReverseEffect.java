public class ReverseEffect implements CardEffect {
    private final GameState state;

    ReverseEffect(GameState state) {
        this.state = state;
    }

    @Override
    public void apply() {
        state.direction *= -1;
        if (state.playerNames.size() == 2) {
            state.next();
            state.next();
        } else {
            state.next();
        }
    }
}
