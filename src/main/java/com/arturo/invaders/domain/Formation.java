package com.arturo.invaders.domain;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Rejilla de ovnis que avanza de lado, baja al tocar un borde y acelera al quedar menos. */
public final class Formation {

    private final GameConfig config;
    private final double waveMultiplier;
    private final List<Alien> aliens = new ArrayList<>();
    private int direction = 1;

    public Formation(GameConfig config, double waveMultiplier) {
        this.config = config;
        this.waveMultiplier = waveMultiplier;
        double totalWidth = config.cols() * config.alienWidth() + (config.cols() - 1) * config.alienSpacingX();
        double left = (config.width() - totalWidth) / 2;
        for (int row = 0; row < config.rows(); row++) {
            int gridRow = config.rows() - 1 - row;
            double y = config.formationTop() + gridRow * (config.alienHeight() + config.alienSpacingY());
            for (int col = 0; col < config.cols(); col++) {
                aliens.add(new Alien(row, col, left + col * (config.alienWidth() + config.alienSpacingX()), y));
            }
        }
    }

    public List<Alien> aliens() {
        return Collections.unmodifiableList(aliens);
    }

    public int direction() {
        return direction;
    }

    public int aliveCount() {
        int n = 0;
        for (Alien a : aliens) {
            if (a.alive()) {
                n++;
            }
        }
        return n;
    }

    /** Factor 1 con todos vivos, linealmente hasta {@code maxSpeedFactor} con uno solo. */
    public double speedFactor() {
        int total = aliens.size();
        int alive = aliveCount();
        if (alive <= 1 || total <= 1) {
            return config.maxSpeedFactor();
        }
        double dead = (double) (total - alive) / (total - 1);
        return 1 + (config.maxSpeedFactor() - 1) * dead;
    }

    public double speed() {
        return config.formationBaseSpeed() * waveMultiplier * speedFactor();
    }

    void update(double dt) {
        double minX = Double.POSITIVE_INFINITY;
        double maxRight = Double.NEGATIVE_INFINITY;
        for (Alien a : aliens) {
            if (a.alive()) {
                minX = Math.min(minX, a.x());
                maxRight = Math.max(maxRight, a.x() + config.alienWidth());
            }
        }
        if (minX == Double.POSITIVE_INFINITY) {
            return;
        }
        double dx = direction * speed() * dt;
        double overshoot = 0;
        if (direction > 0 && maxRight + dx > config.width()) {
            overshoot = maxRight + dx - config.width();
        } else if (direction < 0 && minX + dx < 0) {
            overshoot = minX + dx;
        }
        if (overshoot == 0) {
            shiftAll(dx, 0);
        } else {
            shiftAll(dx - overshoot, config.dropStep());
            direction = -direction;
        }
    }

    private void shiftAll(double dx, double dy) {
        for (Alien a : aliens) {
            a.shift(dx, dy);
        }
    }
}
