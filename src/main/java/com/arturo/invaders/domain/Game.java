package com.arturo.invaders.domain;

import java.util.ArrayList;
import java.util.List;

/** Agregado raíz. Cada historia añade aquí su parte de la simulación. */
public final class Game {

    private final GameConfig config;
    private final RandomSource random;
    private final List<GameEvent> events = new ArrayList<>();

    private GameState state = GameState.MENU;
    private int score;
    private int highScore;
    private int wave = 1;

    public Game(GameConfig config, RandomSource random, int highScore) {
        this.config = config;
        this.random = random;
        this.highScore = highScore;
    }

    /** Avanza un paso fijo; en MENU, PAUSED y GAME_OVER no avanza ningún temporizador. */
    public void update(double dt, InputState input) {
        events.clear();
        switch (state) {
            case MENU -> {
                if (input.startPressed()) {
                    state = GameState.PLAYING;
                }
            }
            case PLAYING -> {
                if (input.pausePressed()) {
                    state = GameState.PAUSED;
                }
            }
            case PAUSED -> {
                if (input.pausePressed()) {
                    state = GameState.PLAYING;
                }
            }
            case GAME_OVER -> {
                if (input.startPressed()) {
                    state = GameState.MENU;
                }
            }
        }
    }

    /** Eventos del último {@link #update}; la lista devuelta es de solo lectura. */
    public List<GameEvent> drainEvents() {
        return List.copyOf(events);
    }

    public GameConfig config() {
        return config;
    }

    public GameState state() {
        return state;
    }

    public int score() {
        return score;
    }

    public int highScore() {
        return highScore;
    }

    public int wave() {
        return wave;
    }

    RandomSource random() {
        return random;
    }
}
