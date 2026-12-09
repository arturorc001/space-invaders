package com.arturo.invaders.domain;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

class FormationTest {

    private static final double DT = 1.0 / 60;

    private final GameConfig config = GameConfig.defaults();
    private final Formation formation = new Formation(config, 1.0);

    private double minX() {
        return formation.aliens().stream().filter(Alien::alive).mapToDouble(Alien::x).min().orElseThrow();
    }

    private double maxRight() {
        return formation.aliens().stream().filter(Alien::alive)
                .mapToDouble(a -> a.x() + config.alienWidth()).max().orElseThrow();
    }

    private double topY() {
        return formation.aliens().stream().filter(Alien::alive).mapToDouble(Alien::y).min().orElseThrow();
    }

    @Test
    void buildsRowsByColsGridWithBottomRowZero() {
        assertThat(formation.aliens()).hasSize(config.rows() * config.cols());
        assertThat(formation.aliveCount()).isEqualTo(28);
        Alien bottom = formation.aliens().stream().filter(a -> a.row() == 0).findFirst().orElseThrow();
        Alien top = formation.aliens().stream().filter(a -> a.row() == config.rows() - 1).findFirst().orElseThrow();
        assertThat(bottom.y()).isGreaterThan(top.y());
        assertThat(formation.direction()).isEqualTo(1);
    }

    @Test
    void movesAtBaseSpeedWithAllAlive() {
        double before = minX();
        formation.update(DT);
        assertThat(minX() - before).isCloseTo(config.formationBaseSpeed() * DT, within(1e-9));
    }

    @Test
    void dropsAndReversesAtRightEdge() {
        double y0 = topY();
        int guard = 0;
        while (formation.direction() == 1 && guard++ < 10_000) {
            formation.update(DT);
        }
        assertThat(formation.direction()).isEqualTo(-1);
        assertThat(topY() - y0).isCloseTo(config.dropStep(), within(1e-9));
        assertThat(maxRight()).isLessThanOrEqualTo(config.width());
    }

    @Test
    void goesBackAndForthAndDropsEachEdge() {
        double y0 = topY();
        int guard = 0;
        while (formation.direction() == 1 && guard++ < 10_000) {
            formation.update(DT);
        }
        while (formation.direction() == -1 && guard++ < 20_000) {
            formation.update(DT);
        }
        assertThat(formation.direction()).isEqualTo(1);
        assertThat(topY() - y0).isCloseTo(2 * config.dropStep(), within(1e-9));
        assertThat(minX()).isGreaterThanOrEqualTo(0);
    }

    @Test
    void speedFactorGrowsAsAliensDieUpToMax() {
        assertThat(formation.speedFactor()).isCloseTo(1.0, within(1e-9));
        formation.aliens().subList(0, 14).forEach(Alien::kill);
        double half = formation.speedFactor();
        assertThat(half).isGreaterThan(1.0).isLessThan(config.maxSpeedFactor());
        formation.aliens().subList(14, 27).forEach(Alien::kill);
        assertThat(formation.aliveCount()).isEqualTo(1);
        assertThat(formation.speedFactor()).isCloseTo(config.maxSpeedFactor(), within(1e-9));
    }

    @Test
    void singleAlienMovesAtMaxSpeedWithoutErrors() {
        formation.aliens().subList(0, 27).forEach(Alien::kill);
        double before = minX();
        formation.update(DT);
        assertThat(minX() - before)
                .isCloseTo(config.formationBaseSpeed() * config.maxSpeedFactor() * DT, within(1e-9));
        for (int i = 0; i < 5000; i++) {
            formation.update(DT);
        }
        assertThat(maxRight()).isLessThanOrEqualTo(config.width());
    }

    @Test
    void waveMultiplierScalesSpeed() {
        Formation faster = new Formation(config, 1.1);
        double before = faster.aliens().get(0).x();
        faster.update(DT);
        assertThat(faster.aliens().get(0).x() - before)
                .isCloseTo(config.formationBaseSpeed() * 1.1 * DT, within(1e-9));
    }

    @Test
    void emptyFormationUpdatesSafely() {
        formation.aliens().forEach(Alien::kill);
        formation.update(DT);
        assertThat(formation.aliveCount()).isZero();
    }
}
