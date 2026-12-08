package com.arturo.invaders.ui;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class GameLoopAccumulatorTest {

    private static final long STEP = GameLoop.STEP_NANOS;

    @Test
    void shortFrameProducesNoStepUntilEnoughTimeAccumulates() {
        GameLoop.Accumulator acc = new GameLoop.Accumulator();
        assertThat(acc.consume(STEP / 2)).isZero();
        assertThat(acc.consume(STEP / 2 + 1)).isEqualTo(1);
    }

    @Test
    void longFrameProducesSeveralSteps() {
        GameLoop.Accumulator acc = new GameLoop.Accumulator();
        assertThat(acc.consume(STEP * 3)).isEqualTo(3);
    }

    @Test
    void remainderIsKeptBetweenFrames() {
        GameLoop.Accumulator acc = new GameLoop.Accumulator();
        int total = 0;
        for (int i = 0; i < 60; i++) {
            total += acc.consume(1_000_000_000L / 60 + 1);
        }
        assertThat(total).isEqualTo(60);
    }

    @Test
    void frameIsCappedAndNegativeIgnored() {
        GameLoop.Accumulator acc = new GameLoop.Accumulator();
        assertThat(acc.consume(10_000_000_000L)).isEqualTo((int) (GameLoop.MAX_FRAME_NANOS / STEP));
        assertThat(new GameLoop.Accumulator().consume(-5)).isZero();
    }
}
