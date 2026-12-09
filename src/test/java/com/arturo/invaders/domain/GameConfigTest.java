package com.arturo.invaders.domain;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class GameConfigTest {

    private static GameConfig with(double width, List<Integer> rowPoints) {
        GameConfig d = GameConfig.defaults();
        return new GameConfig(width, d.height(), d.playerWidth(), d.playerHeight(),
                d.playerBottomMargin(), d.playerSpeed(), d.shootCooldown(), d.maxPlayerBullets(),
                d.bulletWidth(), d.bulletHeight(), d.playerBulletSpeed(), d.enemyBulletSpeed(),
                d.enemyFireInterval(), d.rows(), d.cols(), d.alienWidth(), d.alienHeight(),
                d.alienSpacingX(), d.alienSpacingY(), d.formationTop(), d.formationBaseSpeed(),
                d.maxSpeedFactor(), d.waveSpeedIncrease(), d.dropStep(), d.lives(), d.invulnerability(),
                rowPoints, d.waveBonus(), d.explosionDuration(), d.waveBannerDuration());
    }

    @Test
    void defaultsMatchSpec() {
        GameConfig c = GameConfig.defaults();
        assertThat(c.shootCooldown()).isEqualTo(0.35);
        assertThat(c.maxPlayerBullets()).isEqualTo(3);
        assertThat(c.rows()).isEqualTo(4);
        assertThat(c.cols()).isEqualTo(7);
        assertThat(c.dropStep()).isEqualTo(24);
        assertThat(c.lives()).isEqualTo(3);
        assertThat(c.invulnerability()).isEqualTo(2.0);
        assertThat(c.rowPoints()).containsExactly(10, 20, 30, 40);
        assertThat(c.waveBonus()).isEqualTo(100);
    }

    @Test
    void rejectsRowPointsWithWrongSize() {
        assertThatThrownBy(() -> with(800, List.of(10, 20)))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void rejectsNonPositiveValues() {
        assertThatThrownBy(() -> with(0, GameConfig.defaults().rowPoints()))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("width");
    }
}
