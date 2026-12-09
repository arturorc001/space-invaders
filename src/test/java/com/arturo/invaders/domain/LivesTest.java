package com.arturo.invaders.domain;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class LivesTest {

    private static final double DT = 1.0 / 60;

    private final GameConfig config = GameConfig.defaults();
    private final Game game = new Game(config, new SequenceRandomSource(0.0), 0);

    /** Deja un único ovni vivo y la nave siguiendo sus balas, para que todas impacten. */
    @BeforeEach
    void start() {
        game.update(DT, new InputState(0, Double.NaN, false, false, true));
        game.formation().aliens().stream().skip(1).forEach(Alien::kill);
    }

    private InputState tracking() {
        double target;
        if (!game.enemyBullets().isEmpty()) {
            target = game.enemyBullets().get(0).x() + config.bulletWidth() / 2;
        } else {
            Alien shooter = game.formation().aliens().get(0);
            target = shooter.x() + config.alienWidth() / 2;
        }
        return new InputState(0, target, false, false, false);
    }

    private int stepUntilHit() {
        for (int i = 0; i < 600; i++) {
            game.update(DT, tracking());
            if (game.drainEvents().contains(new GameEvent.PlayerHit())) {
                return i;
            }
        }
        throw new AssertionError("La nave nunca fue alcanzada");
    }

    @Test
    void hitCostsOneLifeAndStartsInvulnerability() {
        stepUntilHit();
        assertThat(game.player().lives()).isEqualTo(config.lives() - 1);
        assertThat(game.player().invulnerableRemaining()).isCloseTo(config.invulnerability(),
                org.assertj.core.data.Offset.offset(1e-9));
        assertThat(game.enemyBullets()).noneMatch(b -> CollisionService.overlaps(
                b.x(), b.y(), config.bulletWidth(), config.bulletHeight(),
                game.player().x(), game.player().y(), config.playerWidth(), config.playerHeight()));
    }

    @Test
    void noLifeLostDuringInvulnerabilityButLostAfterwards() {
        stepUntilHit();
        int livesAfterFirst = game.player().lives();
        List<Integer> hitGaps = new ArrayList<>();
        int sinceFirst = 0;
        for (int i = 0; i < 600 && hitGaps.isEmpty(); i++) {
            double before = game.player().invulnerableRemaining();
            game.update(DT, tracking());
            sinceFirst++;
            if (game.drainEvents().contains(new GameEvent.PlayerHit())) {
                assertThat(before).isLessThanOrEqualTo(DT + 1e-9);
                hitGaps.add(sinceFirst);
            } else if (before > DT) {
                assertThat(game.player().lives()).isEqualTo(livesAfterFirst);
            }
        }
        assertThat(hitGaps).hasSize(1);
        assertThat(hitGaps.get(0) * DT).isGreaterThanOrEqualTo(config.invulnerability() - DT);
        assertThat(game.player().lives()).isEqualTo(livesAfterFirst - 1);
    }

    @Test
    void pauseFreezesInvulnerabilityTimer() {
        stepUntilHit();
        double remaining = game.player().invulnerableRemaining();
        game.update(DT, new InputState(0, Double.NaN, false, true, false));
        for (int i = 0; i < 180; i++) {
            game.update(DT, InputState.NONE);
        }
        assertThat(game.player().invulnerableRemaining()).isEqualTo(remaining);
        game.update(DT, new InputState(0, Double.NaN, false, true, false));
        game.update(DT, InputState.NONE);
        assertThat(game.player().invulnerableRemaining()).isLessThan(remaining);
    }
}
