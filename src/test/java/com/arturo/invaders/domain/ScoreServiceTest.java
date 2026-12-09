package com.arturo.invaders.domain;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ScoreServiceTest {

    private static final double DT = 1.0 / 60;

    private final GameConfig config = GameConfig.defaults();
    private final ScoreService scores = new ScoreService(config);

    @Test
    void pointsGrowFromBottomRowToTop() {
        assertThat(scores.pointsForRow(0)).isEqualTo(10);
        assertThat(scores.pointsForRow(1)).isEqualTo(20);
        assertThat(scores.pointsForRow(2)).isEqualTo(30);
        assertThat(scores.pointsForRow(3)).isEqualTo(40);
        assertThat(scores.waveBonus()).isEqualTo(100);
    }

    @Test
    void invalidRowIsRejected() {
        assertThatThrownBy(() -> scores.pointsForRow(4)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> scores.pointsForRow(-1)).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void shotDestroysOneAlienScoresAndExplodes() {
        Game game = new Game(config, new SequenceRandomSource(0.5), 0);
        game.update(DT, new InputState(0, Double.NaN, false, false, true));
        // Alinear la nave bajo una columna que el avance de la formación mantiene sobre la bala
        InputState aim = new InputState(0, 430, false, false, false);
        for (int i = 0; i < 6; i++) {
            game.update(DT, aim);
        }
        game.update(DT, new InputState(0, 430, true, false, false));

        List<GameEvent> hits = new ArrayList<>();
        for (int i = 0; i < 50 && hits.isEmpty(); i++) {
            game.update(DT, aim);
            hits.addAll(game.drainEvents().stream().filter(e -> e instanceof GameEvent.AlienHit).toList());
        }

        assertThat(hits).containsExactly(new GameEvent.AlienHit(0));
        assertThat(game.score()).isEqualTo(10);
        assertThat(game.formation().aliveCount()).isEqualTo(27);
        assertThat(game.playerBullets()).isEmpty();
        assertThat(game.explosions()).hasSize(1);
    }

    @Test
    void explosionsExpireAfterConfiguredDuration() {
        Game game = new Game(config, new SequenceRandomSource(0.5), 0);
        game.update(DT, new InputState(0, Double.NaN, false, false, true));
        InputState aim = new InputState(0, 430, false, false, false);
        for (int i = 0; i < 6; i++) {
            game.update(DT, aim);
        }
        game.update(DT, new InputState(0, 430, true, false, false));
        for (int i = 0; i < 50 && game.explosions().isEmpty(); i++) {
            game.update(DT, aim);
        }
        assertThat(game.explosions()).hasSize(1);
        int ticks = (int) Math.ceil(config.explosionDuration() / DT) + 2;
        for (int i = 0; i < ticks; i++) {
            game.update(DT, aim);
        }
        assertThat(game.explosions()).isEmpty();
    }
}
