package com.arturo.invaders.domain;

/**
 * Entrada ya normalizada para un paso de simulación.
 *
 * @param moveDir      -1 izquierda, 0 quieto, 1 derecha (teclado)
 * @param targetX      X lógica objetivo del ratón, o NaN si no hay ratón activo
 * @param fire         disparo solicitado
 * @param pausePressed se pulsó pausa en este paso
 * @param startPressed se pulsó iniciar/jugar en este paso
 */
public record InputState(int moveDir, double targetX, boolean fire, boolean pausePressed, boolean startPressed) {

    public static final InputState NONE = new InputState(0, Double.NaN, false, false, false);

    public InputState {
        if (moveDir < -1 || moveDir > 1) {
            throw new IllegalArgumentException("moveDir debe ser -1, 0 o 1");
        }
    }

    public boolean hasTarget() {
        return !Double.isNaN(targetX);
    }
}
