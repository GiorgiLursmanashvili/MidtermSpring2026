public class Card {

    enum Color { R, Y, G, B, NONE }

    enum Rank {
        NUMBER {
            @Override public int basePoints()                     { return 0; }
            @Override public CardEffect createEffect(GameState s) { return new NumberEffect(s); }
            @Override public String toCode(Color color, int num)  { return color.name() + num; }
        },
        SKIP {
            @Override public int basePoints()                     { return 20; }
            @Override public CardEffect createEffect(GameState s) { return new SkipEffect(s); }
            @Override public String toCode(Color color, int num)  { return color.name() + "S"; }
        },
        REVERSE {
            @Override public int basePoints()                     { return 20; }
            @Override public CardEffect createEffect(GameState s) { return new ReverseEffect(s); }
            @Override public String toCode(Color color, int num)  { return color.name() + "R"; }
        },
        DRAW_TWO {
            @Override public int basePoints()                     { return 20; }
            @Override public CardEffect createEffect(GameState s) { return new DrawTwoEffect(s); }
            @Override public String toCode(Color color, int num)  { return color.name() + "+2"; }
        },
        WILD {
            @Override public int basePoints()                     { return 50; }
            @Override public CardEffect createEffect(GameState s) { return new NumberEffect(s); }
            @Override public String toCode(Color color, int num)  { return "W"; }
        },
        WILD_DRAW_FOUR {
            @Override public int basePoints()                     { return 50; }
            @Override public CardEffect createEffect(GameState s) { return new DrawFourEffect(s); }
            @Override public String toCode(Color color, int num)  { return "W4"; }
        };

        public abstract int basePoints();
        public abstract CardEffect createEffect(GameState state);
        public abstract String toCode(Color color, int number);
    }

    final Color color;
    final Rank rank;
    final int number;

    Card(Color color, Rank rank, int number) {
        this.color = color;
        this.rank = rank;
        this.number = number;
    }

    static Card of(String code) {
        if (code.equals("W"))  return new Card(Color.NONE, Rank.WILD, -1);
        if (code.equals("W4")) return new Card(Color.NONE, Rank.WILD_DRAW_FOUR, -1);
        Color color = Color.valueOf(code.substring(0, 1));
        String suffix = code.substring(1);
        if (suffix.equals("S"))  return new Card(color, Rank.SKIP, -1);
        if (suffix.equals("R"))  return new Card(color, Rank.REVERSE, -1);
        if (suffix.equals("+2")) return new Card(color, Rank.DRAW_TWO, -1);
        return new Card(color, Rank.NUMBER, Integer.parseInt(suffix));
    }

    int points() {
        return rank == Rank.NUMBER ? number : rank.basePoints();
    }

    boolean isWild() {
        return color == Color.NONE;
    }

    boolean isLegal(Card upCard, String calledColor) {
        if (isWild()) return true;
        if (color == upCard.color) return true;
        if (!calledColor.isEmpty() && color.name().equals(calledColor)) return true;
        if (rank == upCard.rank && rank != Rank.NUMBER) return true;
        if (rank == Rank.NUMBER && upCard.rank == Rank.NUMBER && number == upCard.number) return true;
        return false;
    }

    CardEffect createEffect(GameState state) {
        return rank.createEffect(state);
    }

    @Override
    public String toString() {
        return rank.toCode(color, number);
    }
}
