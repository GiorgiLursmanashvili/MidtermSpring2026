public class DrawFourEffect implements CardEffect {
    private final GameState state;

    DrawFourEffect(GameState state) {
        this.state = state;
    }

    @Override
    public void apply() {
        state.next();
        Player target = state.players.get(state.currentPlayer);
        for (int drawIndex = 0; drawIndex < 4; drawIndex++) {
            target.hand.add(state.draw());
        }
        if (!state.quiet) {
            System.out.println(target.name + " draws four.");
        }
        state.next();
    }
}