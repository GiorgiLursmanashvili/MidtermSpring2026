public class NumberEffect implements CardEffect {
    private final GameState state;

    NumberEffect(GameState state) {
        this.state = state;
    }

    @Override
    public void apply() {
        state.next();
    }
}
