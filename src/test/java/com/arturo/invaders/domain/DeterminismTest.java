package com.arturo.invaders.domain;

import com.arturo.invaders.SeededRandomSource;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class DeterminismTest {

    private static final double DT = 1.0 / 60;
    private static final InputState START = new InputState(0, Double.NaN, false, false, true);

    private record Result(int score, int wave, int lives, GameState state, int highScore, int ticks) {
    }

    /** Partida con entradas derivadas solo del estado (nave sigue al ovni más bajo y dispara). */
    private static Result play(long seed, int highScore) {
        Game game = new Game(GameConfig.defaults(), new SeededRandomSource(seed), highScore);
        game.update(DT, START);
        int ticks = 0;
        while (game.state() == GameState.PLAYING && ticks < 60 * 600) {
            double target = game.formation().aliens().stream().filter(Alien::alive)
                    .mapToDouble(Alien::x).findFirst().orElse(Double.NaN);
            game.update(DT, new InputState(0, target, true, false, false));
            ticks++;
        }
        return new Result(game.score(), game.wave(), game.player().lives(), game.state(),
                game.highScore(), ticks);
    }

    @Test
    void sameSeedAndInputsGiveSameOutcome() {
        Result a = play(1234L, 0);
        Result b = play(1234L, 0);
        assertThat(a).isEqualTo(b);
        assertThat(a.ticks()).isPositive();
    }

    @Test
    void gameOverRaisesRecordOnlyWhenScoreBeatsIt() {
        Result fresh = play(99L, 0);
        assertThat(fresh.state()).isEqualTo(GameState.GAME_OVER);
        assertThat(fresh.score()).isPositive();
        assertThat(fresh.highScore()).isEqualTo(fresh.score());

        Result withHigh = play(99L, 1_000_000);
        assertThat(withHigh.highScore()).isEqualTo(1_000_000);
    }
}
