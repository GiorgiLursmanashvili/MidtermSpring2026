import java.util.ArrayList;

public class Player {
    String name;
    boolean isHuman;
    ArrayList<Card> hand;

    Player(String name, boolean isHuman) {
        this.name = name;
        this.isHuman = isHuman;
        this.hand = new ArrayList<Card>();
    }
}
