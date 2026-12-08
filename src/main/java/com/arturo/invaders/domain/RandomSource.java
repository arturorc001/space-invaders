package com.arturo.invaders.domain;

/** Fuente de azar inyectable para que la simulación sea reproducible. */
public interface RandomSource {

    /** @return valor en [0, 1) */
    double nextDouble();

    /** @return entero en [0, bound) */
    int nextInt(int bound);
}
