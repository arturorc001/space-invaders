package com.arturo.invaders.domain;

/** Ovni de la formación. La fila 0 es la inferior (10 puntos). */
public final class Alien {

    private final int row;
    private final int col;
    private double x;
    private double y;
    private boolean alive = true;

    Alien(int row, int col, double x, double y) {
        this.row = row;
        this.col = col;
        this.x = x;
        this.y = y;
    }

    public int row() {
        return row;
    }

    public int col() {
        return col;
    }

    public double x() {
        return x;
    }

    public double y() {
        return y;
    }

    public boolean alive() {
        return alive;
    }

    void shift(double dx, double dy) {
        x += dx;
        y += dy;
    }

    void kill() {
        alive = false;
    }
}
