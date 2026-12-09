package com.arturo.invaders.domain;

/** Variantes de {@link GameConfig} para tests que necesitan aislar una regla. */
final class TestConfigs {

    private TestConfigs() {
    }

    static GameConfig with(int lives, double enemyFireInterval, double dropStep, double formationBaseSpeed) {
        GameConfig d = GameConfig.defaults();
        return new GameConfig(d.width(), d.height(), d.playerWidth(), d.playerHeight(),
                d.playerBottomMargin(), d.playerSpeed(), d.shootCooldown(), d.maxPlayerBullets(),
                d.bulletWidth(), d.bulletHeight(), d.playerBulletSpeed(), d.enemyBulletSpeed(),
                enemyFireInterval, d.rows(), d.cols(), d.alienWidth(), d.alienHeight(),
                d.alienSpacingX(), d.alienSpacingY(), d.formationTop(), formationBaseSpeed,
                d.maxSpeedFactor(), d.waveSpeedIncrease(), dropStep, lives, d.invulnerability(),
                d.rowPoints(), d.waveBonus(), d.explosionDuration(), d.waveBannerDuration());
    }
}
