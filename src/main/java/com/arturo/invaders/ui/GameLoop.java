package com.arturo.invaders.ui;

import javafx.animation.AnimationTimer;

/** Bucle con paso fijo de 1/60 s (acumulador); el render usa el último estado. */
public final class GameLoop extends AnimationTimer {

    public static final long STEP_NANOS = 1_000_000_000L / 60;
    public static final long MAX_FRAME_NANOS = 250_000_000L;

    private final Accumulator accumulator = new Accumulator();
    private final Runnable update;
    private final Runnable render;
    private long last = -1;

    public GameLoop(Runnable update, Runnable render) {
        this.update = update;
        this.render = render;
    }

    @Override
    public void handle(long now) {
        if (last >= 0) {
            int steps = accumulator.consume(now - last);
            for (int i = 0; i < steps; i++) {
                update.run();
            }
        }
        last = now;
        render.run();
    }

    @Override
    public void stop() {
        super.stop();
        last = -1;
    }

    /** Lógica de acumulación pura (sin JavaFX) para poder probarla. */
    public static final class Accumulator {

        private long pending;

        /** @return número de pasos fijos a ejecutar tras {@code deltaNanos} de tiempo real */
        public int consume(long deltaNanos) {
            pending += Math.min(Math.max(deltaNanos, 0), MAX_FRAME_NANOS);
            int steps = (int) (pending / STEP_NANOS);
            pending -= steps * STEP_NANOS;
            return steps;
        }
    }
}
