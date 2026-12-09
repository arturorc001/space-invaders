package com.arturo.invaders.domain;

/** Reglas de puntuación: puntos por fila (0 = inferior) y bonus de oleada. */
public final class ScoreService {

    private final GameConfig config;

    public ScoreService(GameConfig config) {
        this.config = config;
    }

    public int pointsForRow(int row) {
        if (row < 0 || row >= config.rowPoints().size()) {
            throw new IllegalArgumentException("Fila fuera de rango: " + row);
        }
        return config.rowPoints().get(row);
    }

    public int waveBonus() {
        return config.waveBonus();
    }
}
