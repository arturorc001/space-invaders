package com.arturo.invaders.domain;

/** RandomSource de test: devuelve los valores dados en ciclo. */
public final class SequenceRandomSource implements RandomSource {

    private final double[] values;
    private int index;

    public SequenceRandomSource(double... values) {
        if (values.length == 0) {
            throw new IllegalArgumentException("Se necesita al menos un valor");
        }
        this.values = values.clone();
    }

    @Override
    public double nextDouble() {
        double v = values[index];
        index = (index + 1) % values.length;
        return v;
    }

    @Override
    public int nextInt(int bound) {
        return (int) (nextDouble() * bound);
    }
}
