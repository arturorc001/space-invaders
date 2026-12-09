package com.arturo.invaders.domain;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class CollisionServiceTest {

    private final GameConfig config = GameConfig.defaults();
    private final CollisionService collisions = new CollisionService(config);

    private Bullet playerBullet(double x, double y) {
        return new Bullet(Bullet.Owner.PLAYER, x, y, -1);
    }

    private Bullet enemyBullet(double x, double y) {
        return new Bullet(Bullet.Owner.ENEMY, x, y, 1);
    }

    @Test
    void overlapsDetectsOverlapAndRejectsTouchingEdges() {
        assertThat(CollisionService.overlaps(0, 0, 10, 10, 5, 5, 10, 10)).isTrue();
        assertThat(CollisionService.overlaps(0, 0, 10, 10, 10, 0, 10, 10)).isFalse();
        assertThat(CollisionService.overlaps(0, 0, 10, 10, 0, 10, 10, 10)).isFalse();
        assertThat(CollisionService.overlaps(0, 0, 10, 10, 9.999, 0, 10, 10)).isTrue();
        assertThat(CollisionService.overlaps(0, 0, 10, 10, 50, 50, 10, 10)).isFalse();
    }

    @Test
    void playerBulletHitsAlien() {
        Alien alien = new Alien(0, 0, 100, 100);
        assertThat(collisions.bulletHitsAlien(playerBullet(110, 100), alien)).isTrue();
        assertThat(collisions.bulletHitsAlien(playerBullet(300, 100), alien)).isFalse();
    }

    @Test
    void bulletTouchingAlienEdgeDoesNotHit() {
        Alien alien = new Alien(0, 0, 100, 100);
        double justBelow = 100 + config.alienHeight();
        assertThat(collisions.bulletHitsAlien(playerBullet(110, justBelow), alien)).isFalse();
    }

    @Test
    void ownBulletsAreIgnoredByTheirOwnSide() {
        Alien alien = new Alien(0, 0, 100, 100);
        Player player = new Player(config);
        assertThat(collisions.bulletHitsAlien(enemyBullet(110, 100), alien)).isFalse();
        assertThat(collisions.bulletHitsPlayer(playerBullet(player.x() + 1, player.y() + 1), player)).isFalse();
        assertThat(collisions.bulletHitsPlayer(enemyBullet(player.x() + 1, player.y() + 1), player)).isTrue();
    }

    @Test
    void deadAliensAndInactiveBulletsAreIgnored() {
        Alien alien = new Alien(0, 0, 100, 100);
        Bullet bullet = playerBullet(110, 100);
        alien.kill();
        assertThat(collisions.bulletHitsAlien(bullet, alien)).isFalse();
        Alien alive = new Alien(0, 1, 100, 100);
        bullet.deactivate();
        assertThat(collisions.bulletHitsAlien(bullet, alive)).isFalse();
    }

    @Test
    void oneBulletHitsOnlyOneAlien() {
        Alien first = new Alien(0, 0, 100, 100);
        Alien second = new Alien(0, 1, 120, 100);
        Bullet bullet = playerBullet(118, 100);
        assertThat(collisions.bulletHitsAlien(bullet, first)).isTrue();
        assertThat(collisions.bulletHitsAlien(bullet, second)).isTrue();
        assertThat(collisions.firstAlienHit(bullet, List.of(first, second))).containsSame(first);
    }
}
