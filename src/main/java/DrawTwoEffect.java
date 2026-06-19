public class DrawTwoEffect implements CardEffect {
    private final GameState state;

    DrawTwoEffect(GameState state) {
        this.state = state;
    }

    @Override
    public void apply() {
        state.next();
        Player target = state.players.get(state.currentPlayer);
        target.hand.add(state.draw());
        target.hand.add(state.draw());
        if (!state.quiet) {
            System.out.println(target.name + " draws two.");
        }
        state.next();
    }
}
