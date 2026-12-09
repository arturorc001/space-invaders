package com.arturo.invaders.domain;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class GameOverTest {

    private static final double DT = 1.0 / 60;
    private static final InputState START = new InputState(0, Double.NaN, false, false, true);

    private Game started(GameConfig config) {
        Game game = new Game(config, new SequenceRandomSource(0.0), 0);
        game.update(DT, START);
        return game;
    }

    /** Deja un único ovni vivo. */
    private static void keepOneAlien(Game game) {
        game.formation().aliens().stream().skip(1).forEach(Alien::kill);
    }

    /** Nave siguiendo la bala enemiga más cercana (o al ovni) para que todas impacten. */
    private static InputState tracking(Game game) {
        double target;
        if (!game.enemyBullets().isEmpty()) {
            target = game.enemyBullets().get(0).x();
        } else {
            target = game.formation().aliens().get(0).x();
        }
        return new InputState(0, target, false, false, false);
    }

    @Test
    void gameOverWhenLivesReachZero() {
        GameConfig config = GameConfig.defaults();
        Game game = started(config);
        keepOneAlien(game);
        boolean sawEvent = false;
        for (int i = 0; i < 3000 && game.state() == GameState.PLAYING; i++) {
            game.update(DT, tracking(game));
            sawEvent |= game.drainEvents().contains(new GameEvent.GameOver());
        }
        assertThat(game.state()).isEqualTo(GameState.GAME_OVER);
        assertThat(game.player().lives()).isZero();
        assertThat(sawEvent).isTrue();
    }

    @Test
    void gameOverWhenAlienReachesPlayerHeightEvenWithLives() {
        GameConfig config = TestConfigs.with(3, 1000, 150, 400);
        Game game = started(config);
        boolean sawEvent = false;
        for (int i = 0; i < 3000 && game.state() == GameState.PLAYING; i++) {
            game.update(DT, InputState.NONE);
            sawEvent |= game.drainEvents().contains(new GameEvent.GameOver());
        }
        assertThat(game.state()).isEqualTo(GameState.GAME_OVER);
        assertThat(game.player().lives()).isEqualTo(3);
        assertThat(sawEvent).isTrue();
    }

    @Test
    void lastLifeLostAndLastAlienKilledSameTickIsGameOver() {
        GameConfig config = TestConfigs.with(1, 1.0, 24, 40);
        Game game = started(config);
        keepOneAlien(game);
        for (int i = 0; i < 1000 && game.state() == GameState.PLAYING; i++) {
            boolean impactNextTick = !game.enemyBullets().isEmpty()
                    && game.enemyBullets().get(0).y() + config.bulletHeight() + config.enemyBulletSpeed() * DT
                    > game.player().y();
            if (impactNextTick) {
                game.formation().aliens().forEach(Alien::kill);
            }
            game.update(DT, tracking(game));
        }
        assertThat(game.formation().aliveCount()).isZero();
        assertThat(game.state()).isEqualTo(GameState.GAME_OVER);
        assertThat(game.wave()).isEqualTo(1);
    }

    @Test
    void gameOverReturnsToMenuOnStart() {
        GameConfig config = TestConfigs.with(3, 1000, 150, 400);
        Game game = started(config);
        for (int i = 0; i < 3000 && game.state() == GameState.PLAYING; i++) {
            game.update(DT, InputState.NONE);
        }
        game.update(DT, START);
        assertThat(game.state()).isEqualTo(GameState.MENU);
        assertThat(game.score()).isZero();
        assertThat(game.wave()).isEqualTo(1);
        assertThat(game.player().lives()).isEqualTo(3);
        assertThat(game.formation().aliveCount()).isEqualTo(config.rows() * config.cols());
        assertThat(game.enemyBullets()).isEmpty();
    }
}
