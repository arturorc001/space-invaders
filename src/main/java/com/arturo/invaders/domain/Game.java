package com.arturo.invaders.domain;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Agregado raíz. Cada historia añade aquí su parte de la simulación. */
public final class Game {

    private final GameConfig config;
    private final RandomSource random;
    private final List<GameEvent> events = new ArrayList<>();
    private final List<GameEvent> eventsView = Collections.unmodifiableList(events);

    private Player player;
    private Formation formation;
    private final List<Bullet> playerBullets = new ArrayList<>();
    private final List<Bullet> enemyBullets = new ArrayList<>();
    private final List<Explosion> explosions = new ArrayList<>();
    private final CollisionService collisions;
    private final ScoreService scores;
    private final WaveService waves;
    private double enemyFireTimer;
    private double waveBannerRemaining;
    private int livesLostThisWave;

    private GameState state = GameState.MENU;
    private int score;
    private int highScore;
    private int wave = 1;

    public Game(GameConfig config, RandomSource random, int highScore) {
        this.config = config;
        this.random = random;
        this.highScore = highScore;
        this.player = new Player(config);
        this.formation = new Formation(config, 1.0);
        this.collisions = new CollisionService(config);
        this.scores = new ScoreService(config);
        this.waves = new WaveService(config);
        this.enemyFireTimer = config.enemyFireInterval();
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
                } else {
                    updatePlaying(dt, input);
                }
            }
            case PAUSED -> {
                if (input.pausePressed()) {
                    state = GameState.PLAYING;
                }
            }
            case GAME_OVER -> {
                if (input.startPressed()) {
                    startNewGame();
                    state = GameState.MENU;
                }
            }
        }
    }

    private void updatePlaying(double dt, InputState input) {
        player.tickTimers(dt);
        movePlayer(dt, input);
        if (input.fire() && player.canShoot() && playerBullets.size() < config.maxPlayerBullets()) {
            double bx = player.x() + (config.playerWidth() - config.bulletWidth()) / 2;
            playerBullets.add(new Bullet(Bullet.Owner.PLAYER, bx, player.y() - config.bulletHeight(),
                    -config.playerBulletSpeed()));
            player.startCooldown(config.shootCooldown());
            events.add(new GameEvent.ShotFired());
        }
        for (Bullet b : playerBullets) {
            b.advance(dt);
            if (b.y() + config.bulletHeight() < 0) {
                b.deactivate();
            }
        }
        playerBullets.removeIf(b -> !b.active());
        formation.update(dt);

        for (Bullet b : enemyBullets) {
            b.advance(dt);
            if (b.y() > config.height()) {
                b.deactivate();
            }
        }
        fireEnemies(dt);

        resolvePlayerBulletHits();
        resolveEnemyBulletHits();
        for (Explosion e : explosions) {
            e.advance(dt);
        }
        playerBullets.removeIf(b -> !b.active());
        enemyBullets.removeIf(b -> !b.active());
        explosions.removeIf(e -> !e.active());
        waveBannerRemaining = Math.max(0, waveBannerRemaining - dt);
        checkEndOfTick();
    }

    /** Fin de partida tiene prioridad sobre superar la oleada (mismo tick ⇒ GAME_OVER). */
    private void checkEndOfTick() {
        if (player.lives() == 0 || invaded()) {
            state = GameState.GAME_OVER;
            highScore = Math.max(highScore, score);
            events.add(new GameEvent.GameOver());
        } else if (formation.aliveCount() == 0) {
            startNextWave();
        }
    }

    private boolean invaded() {
        for (Alien a : formation.aliens()) {
            if (a.alive() && a.y() + config.alienHeight() >= player.y()) {
                return true;
            }
        }
        return false;
    }

    private void startNextWave() {
        int bonus = livesLostThisWave == 0 ? scores.waveBonus() : 0;
        score += bonus;
        events.add(new GameEvent.WaveCleared(bonus));
        wave++;
        livesLostThisWave = 0;
        formation = waves.newFormation(wave);
        playerBullets.clear();
        enemyBullets.clear();
        enemyFireTimer = config.enemyFireInterval();
        waveBannerRemaining = config.waveBannerDuration();
    }

    private void startNewGame() {
        score = 0;
        wave = 1;
        livesLostThisWave = 0;
        player = new Player(config);
        formation = waves.newFormation(1);
        playerBullets.clear();
        enemyBullets.clear();
        explosions.clear();
        enemyFireTimer = config.enemyFireInterval();
        waveBannerRemaining = 0;
    }

    /** Segundos restantes del aviso "¡Oleada superada!". */
    public double waveBannerRemaining() {
        return waveBannerRemaining;
    }

    private void fireEnemies(double dt) {
        enemyFireTimer -= dt;
        if (enemyFireTimer > 0) {
            return;
        }
        enemyFireTimer += config.enemyFireInterval();
        Alien[] lowest = new Alien[config.cols()];
        int columns = 0;
        for (Alien a : formation.aliens()) {
            if (!a.alive()) {
                continue;
            }
            if (lowest[a.col()] == null) {
                columns++;
            }
            if (lowest[a.col()] == null || a.row() < lowest[a.col()].row()) {
                lowest[a.col()] = a;
            }
        }
        if (columns == 0) {
            return;
        }
        int pick = random.nextInt(columns);
        for (Alien a : lowest) {
            if (a != null && pick-- == 0) {
                double bx = a.x() + (config.alienWidth() - config.bulletWidth()) / 2;
                enemyBullets.add(new Bullet(Bullet.Owner.ENEMY, bx, a.y() + config.alienHeight(),
                        config.enemyBulletSpeed()));
                return;
            }
        }
    }

    private void resolvePlayerBulletHits() {
        for (Bullet b : playerBullets) {
            collisions.firstAlienHit(b, formation.aliens()).ifPresent(alien -> {
                alien.kill();
                b.deactivate();
                score += scores.pointsForRow(alien.row());
                explosions.add(new Explosion(alien.x() + config.alienWidth() / 2,
                        alien.y() + config.alienHeight() / 2, config.explosionDuration()));
                events.add(new GameEvent.AlienHit(alien.row()));
            });
        }
    }

    private void resolveEnemyBulletHits() {
        for (Bullet b : enemyBullets) {
            if (collisions.bulletHitsPlayer(b, player)) {
                b.deactivate();
                if (!player.invulnerable()) {
                    player.loseLife(config.invulnerability());
                    livesLostThisWave++;
                    events.add(new GameEvent.PlayerHit());
                }
            }
        }
    }

    private void movePlayer(double dt, InputState input) {
        double maxStep = config.playerSpeed() * dt;
        if (input.hasTarget()) {
            double delta = input.targetX() - (player.x() + config.playerWidth() / 2);
            player.moveBy(Math.max(-maxStep, Math.min(maxStep, delta)));
        } else {
            player.moveBy(input.moveDir() * maxStep);
        }
    }

    public Player player() {
        return player;
    }

    public Formation formation() {
        return formation;
    }

    /** Balas del jugador (solo lectura). */
    public List<Bullet> playerBullets() {
        return Collections.unmodifiableList(playerBullets);
    }

    /** Balas enemigas (solo lectura). */
    public List<Bullet> enemyBullets() {
        return Collections.unmodifiableList(enemyBullets);
    }

    /** Explosiones activas (solo lectura). */
    public List<Explosion> explosions() {
        return Collections.unmodifiableList(explosions);
    }

    /** Eventos del último {@link #update}; vista de solo lectura válida hasta el siguiente update. */
    public List<GameEvent> drainEvents() {
        return eventsView;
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
