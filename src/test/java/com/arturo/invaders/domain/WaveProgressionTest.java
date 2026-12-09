package com.arturo.invaders.domain;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

class WaveProgressionTest {

    private static final double DT = 1.0 / 60;

    private final GameConfig config = GameConfig.defaults();
    private final Game game = new Game(config, new SequenceRandomSource(0.0), 0);

    private void clearFormation() {
        game.formation().aliens().forEach(Alien::kill);
    }

    private void start() {
        game.update(DT, new InputState(0, Double.NaN, false, false, true));
    }

    /** Pierde una vida: un único ovni dispara y la nave sigue su bala. */
    private void loseOneLife() {
        game.formation().aliens().stream().skip(1).forEach(Alien::kill);
        for (int i = 0; i < 600 && game.player().lives() == config.lives(); i++) {
            double target = game.enemyBullets().isEmpty()
                    ? game.formation().aliens().get(0).x()
                    : game.enemyBullets().get(0).x();
            game.update(DT, new InputState(0, target, false, false, false));
        }
        assertThat(game.player().lives()).isEqualTo(config.lives() - 1);
    }

    @Test
    void clearingWaveWithoutLosingLivesGivesBonusAndNextWave() {
        start();
        clearFormation();
        game.update(DT, InputState.NONE);

        assertThat(game.drainEvents()).contains(new GameEvent.WaveCleared(config.waveBonus()));
        assertThat(game.score()).isEqualTo(config.waveBonus());
        assertThat(game.wave()).isEqualTo(2);
        assertThat(game.state()).isEqualTo(GameState.PLAYING);
        assertThat(game.formation().aliveCount()).isEqualTo(config.rows() * config.cols());
        assertThat(game.formation().speed()).isCloseTo(config.formationBaseSpeed() * 1.1, within(1e-9));
        assertThat(game.waveBannerRemaining()).isCloseTo(config.waveBannerDuration(), within(DT + 1e-9));
    }

    @Test
    void noBonusWhenALifeWasLostButScoreAndLivesAreKept() {
        start();
        loseOneLife();
        clearFormation();
        game.update(DT, InputState.NONE);

        assertThat(game.drainEvents()).contains(new GameEvent.WaveCleared(0));
        assertThat(game.score()).isZero();
        assertThat(game.player().lives()).isEqualTo(config.lives() - 1);
        assertThat(game.wave()).isEqualTo(2);
    }

    @Test
    void bonusIsAvailableAgainOnTheFollowingWave() {
        start();
        loseOneLife();
        clearFormation();
        game.update(DT, InputState.NONE);
        clearFormation();
        game.update(DT, InputState.NONE);

        assertThat(game.wave()).isEqualTo(3);
        assertThat(game.score()).isEqualTo(config.waveBonus());
        assertThat(game.formation().speed()).isCloseTo(config.formationBaseSpeed() * 1.21, within(1e-9));
    }

    @Test
    void newWaveClearsBulletsAndKeepsRunning() {
        start();
        for (int i = 0; i < 70; i++) {
            game.update(DT, InputState.NONE);
        }
        assertThat(game.enemyBullets()).isNotEmpty();
        clearFormation();
        game.update(DT, InputState.NONE);
        assertThat(game.enemyBullets()).isEmpty();
        assertThat(game.playerBullets()).isEmpty();
    }

    @Test
    void waveBannerCountsDownOnlyWhilePlaying() {
        start();
        clearFormation();
        game.update(DT, InputState.NONE);
        game.update(DT, new InputState(0, Double.NaN, false, true, false));
        double frozen = game.waveBannerRemaining();
        for (int i = 0; i < 60; i++) {
            game.update(DT, InputState.NONE);
        }
        assertThat(game.waveBannerRemaining()).isEqualTo(frozen);
        game.update(DT, new InputState(0, Double.NaN, false, true, false));
        game.update(DT, InputState.NONE);
        assertThat(game.waveBannerRemaining()).isLessThan(frozen);
    }
}
