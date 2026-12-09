package com.arturo.invaders.domain;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class PlayerTest {

    private static final double DT = 1.0 / 60;

    private final GameConfig config = GameConfig.defaults();
    private final Game game = new Game(config, new SequenceRandomSource(0.5), 0);

    private static InputState move(int dir) {
        return new InputState(dir, Double.NaN, false, false, false);
    }

    private static InputState mouse(double x) {
        return new InputState(0, x, false, false, false);
    }

    private void startGame() {
        game.update(DT, new InputState(0, Double.NaN, false, false, true));
    }

    @Test
    void playerStartsCenteredWithConfiguredLives() {
        startGame();
        Player p = game.player();
        assertThat(p.x() + config.playerWidth() / 2).isEqualTo(config.width() / 2);
        assertThat(p.lives()).isEqualTo(config.lives());
    }

    @Test
    void playerNeverLeavesTheArea() {
        startGame();
        for (int i = 0; i < 600; i++) {
            game.update(DT, move(-1));
        }
        assertThat(game.player().x()).isZero();
        for (int i = 0; i < 600; i++) {
            game.update(DT, move(1));
        }
        assertThat(game.player().x()).isEqualTo(config.width() - config.playerWidth());
    }

    @Test
    void keyboardMovesAtPlayerSpeed() {
        startGame();
        double before = game.player().x();
        game.update(DT, move(1));
        assertThat(game.player().x() - before).isCloseTo(config.playerSpeed() * DT, org.assertj.core.data.Offset.offset(1e-9));
    }

    @Test
    void mouseMovesAtSameSpeedWithoutJumping() {
        startGame();
        double before = game.player().x();
        game.update(DT, mouse(config.width()));
        assertThat(game.player().x() - before).isCloseTo(config.playerSpeed() * DT, org.assertj.core.data.Offset.offset(1e-9));
    }

    @Test
    void mouseStopsAtTargetAndIsClamped() {
        startGame();
        for (int i = 0; i < 300; i++) {
            game.update(DT, mouse(300));
        }
        assertThat(game.player().x() + config.playerWidth() / 2).isCloseTo(300, org.assertj.core.data.Offset.offset(1e-9));
        for (int i = 0; i < 300; i++) {
            game.update(DT, mouse(-500));
        }
        assertThat(game.player().x()).isZero();
    }

    @Test
    void doesNotMoveWhilePausedOrInMenu() {
        game.update(DT, move(1));
        double menuX = game.player().x();
        startGame();
        assertThat(game.player().x()).isEqualTo(menuX);
        game.update(DT, new InputState(0, Double.NaN, false, true, false));
        game.update(DT, move(1));
        assertThat(game.player().x()).isEqualTo(menuX);
    }
}
