package com.arturo.invaders.domain;

/** Explosión visual activa mientras {@code elapsed < duration}. */
public final class Explosion {

    private final double x;
    private final double y;
    private final double duration;
    private double elapsed;

    Explosion(double x, double y, double duration) {
        this.x = x;
        this.y = y;
        this.duration = duration;
    }

    /** Centro de la explosión. */
    public double x() {
        return x;
    }

    public double y() {
        return y;
    }

    public double elapsed() {
        return elapsed;
    }

    /** Progreso 0..1. */
    public double progress() {
        return Math.min(1, elapsed / duration);
    }

    public boolean active() {
        return elapsed < duration;
    }

    void advance(double dt) {
        elapsed += dt;
    }
}
