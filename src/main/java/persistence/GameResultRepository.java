package persistence;

import java.time.Instant;
import java.util.List;

/** Domain-facing persistence boundary for game history. Implementations hide
 *  the database and ORM details; game code only sees these methods. */
public interface GameResultRepository {
    void save(GameResult result);

    /** Most recently played games first. */
    List<GameSummary> recentGames(int limit);

    /** Number of games each player has won, most wins first. */
    List<PlayerWins> winCounts();

    /** The highest individual scores, highest first. */
    List<HighScore> highestScores(int limit);

    record GameSummary(Instant playedAt, int rounds, String winner, int playerCount) {
    }

    record PlayerWins(String name, long wins) {
    }

    record HighScore(String name, int score, Instant playedAt) {
    }
}
