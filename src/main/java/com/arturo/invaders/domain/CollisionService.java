package com.arturo.invaders.domain;

import java.util.List;
import java.util.Optional;

/** Colisiones AABB entre balas, ovnis y nave. Tocar el borde exacto no cuenta como colisión. */
public final class CollisionService {

    private final GameConfig config;

    public CollisionService(GameConfig config) {
        this.config = config;
    }

    public static boolean overlaps(double ax, double ay, double aw, double ah,
                                   double bx, double by, double bw, double bh) {
        return ax < bx + bw && bx < ax + aw && ay < by + bh && by < ay + ah;
    }

    /** Solo las balas del jugador impactan ovnis. */
    public boolean bulletHitsAlien(Bullet bullet, Alien alien) {
        return bullet.owner() == Bullet.Owner.PLAYER && bullet.active() && alien.alive()
                && overlaps(bullet.x(), bullet.y(), config.bulletWidth(), config.bulletHeight(),
                alien.x(), alien.y(), config.alienWidth(), config.alienHeight());
    }

    /** Solo las balas enemigas impactan la nave. */
    public boolean bulletHitsPlayer(Bullet bullet, Player player) {
        return bullet.owner() == Bullet.Owner.ENEMY && bullet.active()
                && overlaps(bullet.x(), bullet.y(), config.bulletWidth(), config.bulletHeight(),
                player.x(), player.y(), config.playerWidth(), config.playerHeight());
    }

    /** Un único ovni por bala: el primero de la lista que solape. */
    public Optional<Alien> firstAlienHit(Bullet bullet, List<Alien> aliens) {
        for (Alien alien : aliens) {
            if (bulletHitsAlien(bullet, alien)) {
                return Optional.of(alien);
            }
        }
        return Optional.empty();
    }
}
