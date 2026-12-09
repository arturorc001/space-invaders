package com.arturo.invaders.ui;

import com.arturo.invaders.domain.Alien;
import com.arturo.invaders.domain.Bullet;
import com.arturo.invaders.domain.Explosion;
import com.arturo.invaders.domain.Game;
import com.arturo.invaders.domain.GameConfig;
import com.arturo.invaders.domain.GameState;
import com.arturo.invaders.domain.Player;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.TextAlignment;

import java.util.Random;

/** Dibuja el estado del dominio en coordenadas lógicas, escalado sin suavizado. */
public final class Renderer {

    private static final Color BACKGROUND = Color.rgb(5, 5, 20);
    private static final double BLINK_HZ = 2.5;
    private static final Font HUD_FONT = Font.font("Monospaced", 20);
    private static final Font TITLE_FONT = Font.font("Monospaced", FontWeight.BOLD, 40);
    private static final long THRUSTER_FRAME_NANOS = 200_000_000L;
    private static final Color[] EXPLOSION_COLORS = {Color.YELLOW, Color.ORANGE, Color.ORANGERED};

    private final Canvas canvas;
    private final GameConfig config;
    private final SpriteAtlas sprites;
    private final Image playerImage;
    private final Image bulletPlayer;
    private final Image bulletEnemy;
    private final Image[] alienImages;
    private final Image[] thrusterImages;
    private final StarLayer[] starLayers;

    public Renderer(Canvas canvas, GameConfig config, SpriteAtlas sprites) {
        this.canvas = canvas;
        this.config = config;
        this.sprites = sprites;
        this.playerImage = sprites.get("player");
        this.bulletPlayer = sprites.get("bullet-player");
        this.bulletEnemy = sprites.get("bullet-enemy");
        this.alienImages = new Image[config.rows()];
        for (int row = 0; row < alienImages.length; row++) {
            alienImages[row] = sprites.get("alien-row-" + row);
        }
        this.thrusterImages = new Image[] {sprites.get("thruster-0"), sprites.get("thruster-1")};
        Random rnd = new Random(42);
        this.starLayers = new StarLayer[] {
            buildStars(rnd, 50, 1, 12, Color.rgb(120, 120, 160)),
            buildStars(rnd, 25, 2, 35, Color.rgb(230, 230, 255))
        };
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
        drawStars(g);

        for (Alien a : game.formation().aliens()) {
            if (a.alive()) {
                g.drawImage(alienImages[a.row()], a.x(), a.y(), config.alienWidth(), config.alienHeight());
            }
        }
        for (Bullet b : game.playerBullets()) {
            g.drawImage(bulletPlayer, b.x(), b.y(), config.bulletWidth(), config.bulletHeight());
        }
        for (Bullet b : game.enemyBullets()) {
            g.drawImage(bulletEnemy, b.x(), b.y(), config.bulletWidth(), config.bulletHeight());
        }
        Player p = game.player();
        if (!p.invulnerable() || ((int) (p.invulnerableRemaining() * BLINK_HZ * 2)) % 2 == 0) {
            g.drawImage(playerImage, p.x(), p.y(), config.playerWidth(), config.playerHeight());
            // Propulsor de 2 fotogramas a 2.5 Hz (por debajo del límite de 3 Hz)
            Image flame = thrusterImages[(int) ((System.nanoTime() / THRUSTER_FRAME_NANOS) % 2)];
            double fw = config.playerWidth() / 4;
            g.drawImage(flame, p.x() + (config.playerWidth() - fw) / 2, p.y() + config.playerHeight(), fw, fw * 2 / 3);
        }
        for (Explosion e : game.explosions()) {
            drawExplosion(g, e);
        }
        drawHud(g, game);
        drawOverlays(g, game);
    }

    private void drawStars(GraphicsContext g) {
        double seconds = System.nanoTime() / 1e9;
        for (StarLayer layer : starLayers) {
            g.setFill(layer.color);
            double shift = seconds * layer.speed;
            for (int i = 0; i < layer.xs.length; i++) {
                double y = (layer.ys[i] + shift) % config.height();
                g.fillRect(layer.xs[i], y, layer.size, layer.size);
            }
        }
    }

    private void drawOverlays(GraphicsContext g, Game game) {
        g.setTextAlign(TextAlignment.CENTER);
        g.setFill(Color.WHITE);
        double cx = config.width() / 2;
        if (game.state() == GameState.MENU) {
            g.setFont(TITLE_FONT);
            g.fillText("Space Invaders", cx, config.height() / 2 - 40);
            g.setFont(HUD_FONT);
            g.fillText("Jugar (Enter o clic)", cx, config.height() / 2 + 10);
            g.fillText("←/→ o A/D mover · Espacio disparar · P pausa · M silencio", cx, config.height() / 2 + 50);
        } else if (game.state() == GameState.PAUSED) {
            g.setFont(TITLE_FONT);
            g.fillText("Pausa", cx, config.height() / 2 - 10);
            g.setFont(HUD_FONT);
            g.fillText("Pulsa P para continuar", cx, config.height() / 2 + 30);
        } else if (game.state() == GameState.GAME_OVER) {
            g.setFont(TITLE_FONT);
            g.fillText("Fin de partida", cx, config.height() / 2 - 10);
            g.setFont(HUD_FONT);
            g.fillText("Puntos " + game.score(), cx, config.height() / 2 + 30);
            g.fillText("Pulsa Enter para continuar", cx, config.height() / 2 + 60);
        } else if (game.state() == GameState.PLAYING && game.waveBannerRemaining() > 0) {
            g.setFont(TITLE_FONT);
            g.fillText("¡Oleada superada!", cx, config.height() / 2);
        }
    }

    private record StarLayer(double[] xs, double[] ys, double size, double speed, Color color) {
    }

    private StarLayer buildStars(Random rnd, int count, double size, double speed, Color color) {
        double[] xs = new double[count];
        double[] ys = new double[count];
        for (int i = 0; i < count; i++) {
            xs[i] = rnd.nextDouble() * config.width();
            ys[i] = rnd.nextDouble() * config.height();
        }
        return new StarLayer(xs, ys, size, speed, color);
    }

    // Tres fases que crecen y se desvanecen sin parpadeo
    private void drawExplosion(GraphicsContext g, Explosion e) {
        int frame = Math.min(2, (int) (e.progress() * 3));
        double radius = config.alienWidth() * (0.3 + 0.25 * frame);
        g.setGlobalAlpha(1.0 - 0.5 * e.progress());
        g.setFill(EXPLOSION_COLORS[frame]);
        g.fillOval(e.x() - radius, e.y() - radius, radius * 2, radius * 2);
        g.setGlobalAlpha(1.0);
    }

    private int cachedScore = -1;
    private String cachedScoreText = "";
    private int cachedHigh = -1;
    private String cachedHighText = "";

    private void drawHud(GraphicsContext g, Game game) {
        if (game.score() != cachedScore) {
            cachedScore = game.score();
            cachedScoreText = String.format("Puntos %010d", cachedScore);
        }
        if (game.highScore() != cachedHigh) {
            cachedHigh = game.highScore();
            cachedHighText = "Récord " + cachedHigh;
        }
        g.setFill(Color.WHITE);
        g.setFont(HUD_FONT);
        g.setTextAlign(TextAlignment.LEFT);
        g.fillText(cachedScoreText, 16, 28);
        g.setTextAlign(TextAlignment.CENTER);
        g.fillText(cachedHighText, config.width() / 2, 28);
        g.setTextAlign(TextAlignment.RIGHT);
        g.fillText("Vidas", config.width() - 16 - game.player().lives() * 28 - 8, 28);
        for (int i = 0; i < game.player().lives(); i++) {
            g.drawImage(playerImage, config.width() - 16 - (i + 1) * 28 + 4, 12, 24, 14);
        }
    }
}
