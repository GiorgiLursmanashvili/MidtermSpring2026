package persistence;

import java.time.Instant;
import java.util.List;

/** Domain value object describing one finished session, independent of JPA.
 *  The game code builds this; the repository decides how to store it. */
public final class GameResult {
    private final Instant playedAt;
    private final int rounds;
    private final List<PlayerScore> scores;
    private final String winnerName;

    public GameResult(Instant playedAt, int rounds, List<PlayerScore> scores, String winnerName) {
        this.playedAt = playedAt;
        this.rounds = rounds;
        this.scores = List.copyOf(scores);
        this.winnerName = winnerName;
    }

    public Instant playedAt() {
        return playedAt;
    }

    public int rounds() {
        return rounds;
    }

    public List<PlayerScore> scores() {
        return scores;
    }

    /** The winning player's name, or {@code null} if no one won. */
    public String winnerName() {
        return winnerName;
    }

    public record PlayerScore(String name, int score) {
    }
}
