package com.arturo.invaders;

import com.arturo.invaders.domain.RandomSource;

import java.util.Random;

/** Fuente de azar con semilla para uso real (fuera de {@code domain}). */
public final class SeededRandomSource implements RandomSource {

    private final Random random;

    public SeededRandomSource(long seed) {
        this.random = new Random(seed);
    }

    @Override
    public double nextDouble() {
        return random.nextDouble();
    }

    @Override
    public int nextInt(int bound) {
        return random.nextInt(bound);
    }
}
