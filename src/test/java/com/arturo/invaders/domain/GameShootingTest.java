package com.arturo.invaders.domain;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class GameShootingTest {

    private static final double DT = 1.0 / 60;

    // Un único ovni casi inmóvil y sin disparos: aísla las reglas de la nave
    private final GameConfig config = TestConfigs.with(3, 1000, 24, 0.001);
    private final Game game = new Game(config, new SequenceRandomSource(0.5), 0);

    private static final InputState FIRE = new InputState(0, Double.NaN, true, false, false);
    private static final InputState PAUSE = new InputState(0, Double.NaN, false, true, false);

    @BeforeEach
    void start() {
        game.update(DT, new InputState(0, Double.NaN, false, false, true));
        game.formation().aliens().stream().skip(1).forEach(Alien::kill);
    }

    private void idle(int ticks) {
        for (int i = 0; i < ticks; i++) {
            game.update(DT, InputState.NONE);
        }
    }

    @Test
    void firingCreatesPlayerBulletAndEvent() {
        game.update(DT, FIRE);
        assertThat(game.playerBullets()).hasSize(1);
        assertThat(game.drainEvents()).containsExactly(new GameEvent.ShotFired());
        Bullet b = game.playerBullets().get(0);
        assertThat(b.owner()).isEqualTo(Bullet.Owner.PLAYER);
        assertThat(b.x() + config.bulletWidth() / 2)
                .isCloseTo(game.player().x() + config.playerWidth() / 2, org.assertj.core.data.Offset.offset(1e-9));
    }

    @Test
    void cooldownBlocksFireUntil350ms() {
        game.update(DT, FIRE);
        // 20 ticks = 333 ms < 350 ms: still cooling down
        for (int i = 0; i < 19; i++) {
            game.update(DT, FIRE);
        }
        assertThat(game.playerBullets()).hasSize(1);
        for (int i = 0; i < 3; i++) {
            game.update(DT, FIRE);
        }
        assertThat(game.playerBullets()).hasSize(2);
    }

    @Test
    void atMostThreePlayerBulletsAlive() {
        for (int i = 0; i < 200; i++) {
            game.update(DT, FIRE);
            assertThat(game.playerBullets().size()).isLessThanOrEqualTo(config.maxPlayerBullets());
        }
        assertThat(game.playerBullets()).hasSize(config.maxPlayerBullets());
    }

    @Test
    void bulletsAreRemovedAfterLeavingTop() {
        game.update(DT, FIRE);
        idle(120);
        assertThat(game.playerBullets()).isEmpty();
    }

    @Test
    void cooldownDoesNotAdvanceWhilePaused() {
        game.update(DT, FIRE);
        game.update(DT, PAUSE);
        for (int i = 0; i < 60; i++) {
            game.update(DT, FIRE);
        }
        assertThat(game.playerBullets()).hasSize(1);
        assertThat(game.player().cooldownRemaining()).isGreaterThan(0);
    }

    @Test
    void bulletsDoNotMoveWhilePaused() {
        game.update(DT, FIRE);
        double y = game.playerBullets().get(0).y();
        game.update(DT, PAUSE);
        idle(30);
        assertThat(game.playerBullets().get(0).y()).isEqualTo(y);
    }
}
