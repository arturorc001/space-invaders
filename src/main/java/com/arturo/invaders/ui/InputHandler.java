package com.arturo.invaders.ui;

import com.arturo.invaders.domain.GameConfig;
import com.arturo.invaders.domain.InputState;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.input.KeyCode;

/** Traduce teclado y ratón a {@link InputState}; gana la última entrada usada y no hay saltos. */
public final class InputHandler {

    private final Canvas canvas;
    private final GameConfig config;

    private boolean left;
    private boolean right;
    private boolean fireKey;
    private boolean mouseDown;
    private boolean mouseActive;
    private double mouseX = Double.NaN;
    private boolean pausePressed;
    private boolean startPressed;
    private boolean mutePressed;

    public InputHandler(Scene scene, Canvas canvas, GameConfig config) {
        this.canvas = canvas;
        this.config = config;

        scene.setOnKeyPressed(e -> {
            KeyCode code = e.getCode();
            switch (code) {
                case LEFT, A -> {
                    left = true;
                    mouseActive = false;
                }
                case RIGHT, D -> {
                    right = true;
                    mouseActive = false;
                }
                case SPACE -> fireKey = true;
                case P, ESCAPE -> pausePressed = true;
                case ENTER -> startPressed = true;
                case M -> mutePressed = true;
                default -> { }
            }
        });
        scene.setOnKeyReleased(e -> {
            switch (e.getCode()) {
                case LEFT, A -> left = false;
                case RIGHT, D -> right = false;
                case SPACE -> fireKey = false;
                default -> { }
            }
        });
        canvas.setOnMouseMoved(e -> onMouse(e.getX()));
        canvas.setOnMouseDragged(e -> onMouse(e.getX()));
        canvas.setOnMousePressed(e -> {
            mouseDown = true;
            startPressed = true;
            onMouse(e.getX());
        });
        canvas.setOnMouseReleased(e -> mouseDown = false);
    }

    private void onMouse(double canvasX) {
        mouseX = canvasX / scale();
        mouseActive = true;
    }

    private double scale() {
        return Math.min(canvas.getWidth() / config.width(), canvas.getHeight() / config.height());
    }

    /** @return true una sola vez por cada pulsación de la tecla de silencio (M) */
    public boolean consumeMute() {
        boolean pressed = mutePressed;
        mutePressed = false;
        return pressed;
    }

    /** Entrada para el siguiente paso de simulación; consume las pulsaciones puntuales. */
    public InputState poll() {
        int dir = (right ? 1 : 0) - (left ? 1 : 0);
        double target = mouseActive && dir == 0 ? mouseX : Double.NaN;
        InputState state = new InputState(dir, target, fireKey || mouseDown, pausePressed, startPressed);
        pausePressed = false;
        startPressed = false;
        return state;
    }
}
