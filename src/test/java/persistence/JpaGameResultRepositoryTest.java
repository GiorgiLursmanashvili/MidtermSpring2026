package persistence;

import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Persistence-layer tests. Each test runs against its own isolated in-memory
 * H2 database, so they never touch the developer's local game-history file.
 */
class JpaGameResultRepositoryTest {

    private JpaGameResultRepository newRepo() {
        String url = "jdbc:h2:mem:test_" + UUID.randomUUID() + ";DB_CLOSE_DELAY=-1";
        return new JpaGameResultRepository("uno", Map.of(
                "jakarta.persistence.jdbc.url", url,
                "hibernate.hbm2ddl.auto", "create-drop"));
    }

    private GameResult win(String winner, int score) {
        return new GameResult(Instant.now(), 1,
                List.of(new GameResult.PlayerScore(winner, score)), winner);
    }

    @Test
    void savesAndListsRecentGames() {
        try (JpaGameResultRepository repo = newRepo()) {
            repo.save(new GameResult(Instant.now(), 3,
                    List.of(new GameResult.PlayerScore("Bot1", 50),
                            new GameResult.PlayerScore("Bot2", 0)),
                    "Bot1"));

            List<GameResultRepository.GameSummary> recent = repo.recentGames(10);
            assertEquals(1, recent.size());
            assertEquals("Bot1", recent.get(0).winner());
            assertEquals(3, recent.get(0).rounds());
            assertEquals(2, recent.get(0).playerCount());
        }
    }

    @Test
    void countsWinsPerPlayer() {
        try (JpaGameResultRepository repo = newRepo()) {
            repo.save(win("Bot1", 40));
            repo.save(win("Bot1", 30));
            repo.save(win("Bot2", 20));

            List<GameResultRepository.PlayerWins> wins = repo.winCounts();
            assertEquals("Bot1", wins.get(0).name());
            assertEquals(2, wins.get(0).wins());
        }
    }

    @Test
    void reportsHighestScores() {
        try (JpaGameResultRepository repo = newRepo()) {
            repo.save(new GameResult(Instant.now(), 1,
                    List.of(new GameResult.PlayerScore("Bot1", 99),
                            new GameResult.PlayerScore("Bot2", 12)),
                    "Bot1"));

            List<GameResultRepository.HighScore> high = repo.highestScores(5);
            assertEquals("Bot1", high.get(0).name());
            assertEquals(99, high.get(0).score());
        }
    }

    @Test
    void reusesPlayersAcrossGames() {
        try (JpaGameResultRepository repo = newRepo()) {
            repo.save(win("Bot1", 10));
            repo.save(win("Bot1", 20));
            // One player winning twice proves the player row is reused, not duplicated.
            assertEquals(1, repo.winCounts().size());
            assertEquals(2, repo.winCounts().get(0).wins());
        }
    }

    @Test
    void handlesGameWithNoWinner() {
        try (JpaGameResultRepository repo = newRepo()) {
            repo.save(new GameResult(Instant.now(), 1,
                    List.of(new GameResult.PlayerScore("Bot1", 0),
                            new GameResult.PlayerScore("Bot2", 0)),
                    null));

            assertTrue(repo.winCounts().isEmpty());
            assertEquals("(none)", repo.recentGames(1).get(0).winner());
        }
    }
}
