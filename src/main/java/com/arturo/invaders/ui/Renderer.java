package com.arturo.invaders.ui;

import com.arturo.invaders.domain.Game;
import com.arturo.invaders.domain.GameConfig;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

/** Dibuja el estado del dominio en coordenadas lógicas, escalado sin suavizado. */
public final class Renderer {

    private static final Color BACKGROUND = Color.rgb(5, 5, 20);

    private final Canvas canvas;
    private final GameConfig config;
    private final SpriteAtlas sprites;

    public Renderer(Canvas canvas, GameConfig config, SpriteAtlas sprites) {
        this.canvas = canvas;
        this.config = config;
        this.sprites = sprites;
    }

    public SpriteAtlas sprites() {
        return sprites;
    }

    public void render(Game game) {
        GraphicsContext g = canvas.getGraphicsContext2D();
        g.setImageSmoothing(false);

        g.setTransform(1, 0, 0, 1, 0, 0);
        g.setFill(Color.BLACK);
        g.fillRect(0, 0, canvas.getWidth(), canvas.getHeight());

        double scale = Math.min(canvas.getWidth() / config.width(), canvas.getHeight() / config.height());
        g.setTransform(scale, 0, 0, scale, 0, 0);
        g.setFill(BACKGROUND);
        g.fillRect(0, 0, config.width(), config.height());
    }
}
