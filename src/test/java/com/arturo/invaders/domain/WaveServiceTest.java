package com.arturo.invaders.domain;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.within;

class WaveServiceTest {

    private final GameConfig config = GameConfig.defaults();
    private final WaveService waves = new WaveService(config);

    @Test
    void speedMultiplierGrowsTenPercentPerWave() {
        assertThat(waves.speedMultiplier(1)).isCloseTo(1.0, within(1e-12));
        assertThat(waves.speedMultiplier(2)).isCloseTo(1.1, within(1e-12));
        assertThat(waves.speedMultiplier(3)).isCloseTo(1.21, within(1e-12));
    }

    @Test
    void invalidWaveIsRejected() {
        assertThatThrownBy(() -> waves.speedMultiplier(0)).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void newFormationIsFullAndScaledByWave() {
        Formation first = waves.newFormation(1);
        Formation third = waves.newFormation(3);
        assertThat(first.aliveCount()).isEqualTo(config.rows() * config.cols());
        assertThat(third.aliveCount()).isEqualTo(config.rows() * config.cols());
        assertThat(third.speed()).isCloseTo(first.speed() * 1.21, within(1e-9));
    }
}
