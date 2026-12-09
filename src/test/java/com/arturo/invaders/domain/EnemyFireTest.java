package com.arturo.invaders.domain;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

class EnemyFireTest {

    private static final double DT = 1.0 / 60;

    private final GameConfig config = GameConfig.defaults();
    // 0.0 => siempre la primera columna con ovnis vivos
    private final Game game = new Game(config, new SequenceRandomSource(0.0), 0);

    @BeforeEach
    void start() {
        game.update(DT, new InputState(0, Double.NaN, false, false, true));
    }

    private void runUntilEnemyBullet() {
        for (int i = 0; i < 120 && game.enemyBullets().isEmpty(); i++) {
            game.update(DT, InputState.NONE);
        }
        assertThat(game.enemyBullets()).isNotEmpty();
    }

    private Alien alien(int row, int col) {
        return game.formation().aliens().stream()
                .filter(a -> a.row() == row && a.col() == col).findFirst().orElseThrow();
    }

    @Test
    void noEnemyFireBeforeTheInterval() {
        for (int i = 0; i < 50; i++) {
            game.update(DT, InputState.NONE);
        }
        assertThat(game.enemyBullets()).isEmpty();
    }

    @Test
    void firesFromLowestAlienOfTheColumn() {
        runUntilEnemyBullet();
        Bullet b = game.enemyBullets().get(0);
        Alien shooter = alien(0, 0);
        assertThat(b.owner()).isEqualTo(Bullet.Owner.ENEMY);
        assertThat(b.x()).isCloseTo(shooter.x() + (config.alienWidth() - config.bulletWidth()) / 2, within(1e-9));
        assertThat(b.y()).isCloseTo(shooter.y() + config.alienHeight(), within(1e-9));
    }

    @Test
    void whenLowestIsDeadTheNextOneInTheColumnFires() {
        alien(0, 0).kill();
        runUntilEnemyBullet();
        Alien shooter = alien(1, 0);
        assertThat(game.enemyBullets().get(0).y()).isCloseTo(shooter.y() + config.alienHeight(), within(1e-9));
    }

    @Test
    void emptyColumnsAreSkipped() {
        for (int row = 0; row < config.rows(); row++) {
            alien(row, 0).kill();
        }
        runUntilEnemyBullet();
        Alien shooter = alien(0, 1);
        assertThat(game.enemyBullets().get(0).x())
                .isCloseTo(shooter.x() + (config.alienWidth() - config.bulletWidth()) / 2, within(1e-9));
    }

    @Test
    void bulletsFallAndAreRemovedBelowTheScreen() {
        runUntilEnemyBullet();
        double y = game.enemyBullets().get(0).y();
        game.update(DT, InputState.NONE);
        assertThat(game.enemyBullets().get(0).y() - y).isCloseTo(config.enemyBulletSpeed() * DT, within(1e-9));
        // el jugador se aparta a un lado para que la bala no le dé
        InputState left = new InputState(-1, Double.NaN, false, false, false);
        for (int i = 0; i < 200; i++) {
            game.update(DT, left);
        }
        assertThat(game.enemyBullets()).allMatch(b -> b.y() < config.height());
    }

    @Test
    void noFireWhilePaused() {
        InputState pause = new InputState(0, Double.NaN, false, true, false);
        game.update(DT, pause);
        for (int i = 0; i < 200; i++) {
            game.update(DT, InputState.NONE);
        }
        assertThat(game.enemyBullets()).isEmpty();
    }
}
