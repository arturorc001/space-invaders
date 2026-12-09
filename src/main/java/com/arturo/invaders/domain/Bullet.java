package com.arturo.invaders.domain;

/** Proyectil; {@code vy} negativo sube. */
public final class Bullet {

    public enum Owner { PLAYER, ENEMY }

    private final Owner owner;
    private final double x;
    private final double vy;
    private double y;
    private boolean active = true;

    Bullet(Owner owner, double x, double y, double vy) {
        this.owner = owner;
        this.x = x;
        this.y = y;
        this.vy = vy;
    }

    public Owner owner() {
        return owner;
    }

    public double x() {
        return x;
    }

    public double y() {
        return y;
    }

    public boolean active() {
        return active;
    }

    void advance(double dt) {
        y += vy * dt;
    }

    void deactivate() {
        active = false;
    }
}
