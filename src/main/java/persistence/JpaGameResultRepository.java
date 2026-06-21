package persistence;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.Persistence;

import java.time.Instant;
import java.util.List;
import java.util.Map;

/** JPA/Hibernate implementation of {@link GameResultRepository}. All SQL/JPQL
 *  lives here, behind the domain-facing interface. */
public class JpaGameResultRepository implements GameResultRepository, AutoCloseable {
    private final EntityManagerFactory entityManagerFactory;

    /** Uses the default file-backed "uno" persistence unit. */
    public JpaGameResultRepository() {
        this("uno", Map.of());
    }

    /** Allows tests to point at an isolated in-memory database. */
    public JpaGameResultRepository(String persistenceUnit, Map<String, Object> overrides) {
        this.entityManagerFactory = Persistence.createEntityManagerFactory(persistenceUnit, overrides);
    }

    @Override
    public void save(GameResult result) {
        EntityManager em = entityManagerFactory.createEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            PlayerEntity winner = result.winnerName() == null
                    ? null
                    : findOrCreatePlayer(em, result.winnerName());
            GameEntity game = new GameEntity(result.playedAt(), result.rounds(), winner);
            for (GameResult.PlayerScore ps : result.scores()) {
                PlayerEntity player = findOrCreatePlayer(em, ps.name());
                game.addScore(new GameScoreEntity(player, ps.score()));
            }
            em.persist(game);
            tx.commit();
        } catch (RuntimeException e) {
            if (tx.isActive()) {
                tx.rollback();
            }
            throw e;
        } finally {
            em.close();
        }
    }

    private PlayerEntity findOrCreatePlayer(EntityManager em, String name) {
        List<PlayerEntity> found = em.createQuery(
                        "select p from PlayerEntity p where p.name = :name", PlayerEntity.class)
                .setParameter("name", name)
                .getResultList();
        if (!found.isEmpty()) {
            return found.get(0);
        }
        PlayerEntity player = new PlayerEntity(name);
        em.persist(player);
        return player;
    }

    @Override
    public List<GameSummary> recentGames(int limit) {
        EntityManager em = entityManagerFactory.createEntityManager();
        try {
            return em.createQuery(
                            "select g from GameEntity g order by g.playedAt desc, g.id desc",
                            GameEntity.class)
                    .setMaxResults(limit)
                    .getResultList()
                    .stream()
                    .map(g -> new GameSummary(
                            g.getPlayedAt(),
                            g.getRounds(),
                            g.getWinner() == null ? "(none)" : g.getWinner().getName(),
                            g.getScores().size()))
                    .toList();
        } finally {
            em.close();
        }
    }

    @Override
    public List<PlayerWins> winCounts() {
        EntityManager em = entityManagerFactory.createEntityManager();
        try {
            return em.createQuery(
                            "select w.name, count(g) from GameEntity g join g.winner w "
                            + "group by w.name order by count(g) desc, w.name", Object[].class)
                    .getResultList()
                    .stream()
                    .map(row -> new PlayerWins((String) row[0], (Long) row[1]))
                    .toList();
        } finally {
            em.close();
        }
    }

    @Override
    public List<HighScore> highestScores(int limit) {
        EntityManager em = entityManagerFactory.createEntityManager();
        try {
            return em.createQuery(
                            "select s.player.name, s.score, s.game.playedAt from GameScoreEntity s "
                            + "order by s.score desc, s.game.playedAt desc", Object[].class)
                    .setMaxResults(limit)
                    .getResultList()
                    .stream()
                    .map(row -> new HighScore((String) row[0], (Integer) row[1], (Instant) row[2]))
                    .toList();
        } finally {
            em.close();
        }
    }

    @Override
    public void close() {
        entityManagerFactory.close();
    }
}
