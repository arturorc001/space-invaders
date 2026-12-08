package com.arturo.invaders.domain;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class GameStateTransitionsTest {

    private static final double DT = 1.0 / 60;

    private final Game game = new Game(GameConfig.defaults(), new SequenceRandomSource(0.5), 120);

    private static InputState start() {
        return new InputState(0, Double.NaN, false, false, true);
    }

    private static InputState pause() {
        return new InputState(0, Double.NaN, false, true, false);
    }

    @Test
    void startsInMenuWithHighScore() {
        assertThat(game.state()).isEqualTo(GameState.MENU);
        assertThat(game.highScore()).isEqualTo(120);
        assertThat(game.score()).isZero();
        assertThat(game.wave()).isEqualTo(1);
    }

    @Test
    void startMovesMenuToPlaying() {
        game.update(DT, InputState.NONE);
        assertThat(game.state()).isEqualTo(GameState.MENU);
        game.update(DT, start());
        assertThat(game.state()).isEqualTo(GameState.PLAYING);
    }

    @Test
    void pauseTogglesPlayingAndPaused() {
        game.update(DT, start());
        game.update(DT, pause());
        assertThat(game.state()).isEqualTo(GameState.PAUSED);
        game.update(DT, pause());
        assertThat(game.state()).isEqualTo(GameState.PLAYING);
    }

    @Test
    void eventsAreClearedEachUpdateAndReadOnly() {
        game.update(DT, InputState.NONE);
        assertThat(game.drainEvents()).isEmpty();
        assertThatThrownBy(() -> game.drainEvents().add(new GameEvent.PlayerHit()))
                .isInstanceOf(UnsupportedOperationException.class);
    }

    @Test
    void inputStateValidatesDirection() {
        assertThatThrownBy(() -> new InputState(2, Double.NaN, false, false, false))
                .isInstanceOf(IllegalArgumentException.class);
        assertThat(InputState.NONE.hasTarget()).isFalse();
        assertThat(new InputState(0, 10, false, false, false).hasTarget()).isTrue();
    }
}
