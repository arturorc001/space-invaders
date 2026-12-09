package com.arturo.invaders.domain;

/** Nave del jugador. Invariante: {@code 0 ≤ x ≤ width − playerWidth}. */
public final class Player {

    private final double y;
    private final double minX;
    private final double maxX;
    private double x;
    private int lives;
    private double invulnerableRemaining;
    private double cooldownRemaining;

    Player(GameConfig config) {
        this.minX = 0;
        this.maxX = config.width() - config.playerWidth();
        this.x = maxX / 2;
        this.y = config.height() - config.playerBottomMargin() - config.playerHeight();
        this.lives = config.lives();
    }

    public double x() {
        return x;
    }

    public double y() {
        return y;
    }

    public int lives() {
        return lives;
    }

    public double invulnerableRemaining() {
        return invulnerableRemaining;
    }

    public boolean invulnerable() {
        return invulnerableRemaining > 0;
    }

    public double cooldownRemaining() {
        return cooldownRemaining;
    }

    void moveBy(double dx) {
        x = Math.max(minX, Math.min(maxX, x + dx));
    }

    void tickTimers(double dt) {
        cooldownRemaining = Math.max(0, cooldownRemaining - dt);
        invulnerableRemaining = Math.max(0, invulnerableRemaining - dt);
    }

    boolean canShoot() {
        return cooldownRemaining <= 0;
    }

    void loseLife(double invulnerability) {
        lives = Math.max(0, lives - 1);
        invulnerableRemaining = invulnerability;
    }

    void startCooldown(double seconds) {
        cooldownRemaining = seconds;
    }
}
