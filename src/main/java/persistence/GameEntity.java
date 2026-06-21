package persistence;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

/** One completed session (match): a timestamp, how many rounds were played,
 *  the winner, and the per-player scores. */
@Entity
@Table(name = "games")
public class GameEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "played_at", nullable = false)
    private Instant playedAt;

    @Column(nullable = false)
    private int rounds;

    @ManyToOne
    @JoinColumn(name = "winner_id")
    private PlayerEntity winner;

    @OneToMany(mappedBy = "game", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<GameScoreEntity> scores = new ArrayList<>();

    protected GameEntity() {
        // Required by JPA.
    }

    public GameEntity(Instant playedAt, int rounds, PlayerEntity winner) {
        this.playedAt = playedAt;
        this.rounds = rounds;
        this.winner = winner;
    }

    public void addScore(GameScoreEntity score) {
        score.setGame(this);
        scores.add(score);
    }

    public Long getId() {
        return id;
    }

    public Instant getPlayedAt() {
        return playedAt;
    }

    public int getRounds() {
        return rounds;
    }

    public PlayerEntity getWinner() {
        return winner;
    }

    public List<GameScoreEntity> getScores() {
        return scores;
    }
}
