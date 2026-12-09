package com.arturo.invaders.domain;

/** Reglas de oleadas: dificultad creciente y construcción de formaciones. */
public final class WaveService {

    private final GameConfig config;

    public WaveService(GameConfig config) {
        this.config = config;
    }

    /** {@code (1 + waveSpeedIncrease)^(wave − 1)}. */
    public double speedMultiplier(int wave) {
        if (wave < 1) {
            throw new IllegalArgumentException("La oleada empieza en 1");
        }
        return Math.pow(1 + config.waveSpeedIncrease(), wave - 1);
    }

    public Formation newFormation(int wave) {
        return new Formation(config, speedMultiplier(wave));
    }
}
