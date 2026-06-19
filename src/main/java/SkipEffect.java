public class SkipEffect implements CardEffect {
    private final GameState state;

    SkipEffect(GameState state) {
        this.state = state;
    }

    @Override
    public void apply() {
        state.next();
        state.next();
    }
}
