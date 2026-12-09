package com.arturo.invaders.domain;

import java.util.List;

/**
 * Único lugar con valores de equilibrio del juego (constitución §4).
 * Unidades: píxeles lógicos y segundos.
 */
public record GameConfig(
        double width,
        double height,
        double playerWidth,
        double playerHeight,
        double playerBottomMargin,
        double playerSpeed,
        double shootCooldown,
        int maxPlayerBullets,
        double bulletWidth,
        double bulletHeight,
        double playerBulletSpeed,
        double enemyBulletSpeed,
        double enemyFireInterval,
        int rows,
        int cols,
        double alienWidth,
        double alienHeight,
        double alienSpacingX,
        double alienSpacingY,
        double formationTop,
        double formationBaseSpeed,
        double maxSpeedFactor,
        double waveSpeedIncrease,
        double dropStep,
        int lives,
        double invulnerability,
        List<Integer> rowPoints,
        int waveBonus,
        double explosionDuration,
        double waveBannerDuration) {

    public GameConfig {
        requirePositive(width, "width");
        requirePositive(height, "height");
        requirePositive(playerWidth, "playerWidth");
        requirePositive(playerHeight, "playerHeight");
        requirePositive(playerBottomMargin, "playerBottomMargin");
        requirePositive(playerSpeed, "playerSpeed");
        requirePositive(shootCooldown, "shootCooldown");
        requirePositive(maxPlayerBullets, "maxPlayerBullets");
        requirePositive(bulletWidth, "bulletWidth");
        requirePositive(bulletHeight, "bulletHeight");
        requirePositive(playerBulletSpeed, "playerBulletSpeed");
        requirePositive(enemyBulletSpeed, "enemyBulletSpeed");
        requirePositive(enemyFireInterval, "enemyFireInterval");
        requirePositive(rows, "rows");
        requirePositive(cols, "cols");
        requirePositive(alienWidth, "alienWidth");
        requirePositive(alienHeight, "alienHeight");
        requirePositive(alienSpacingX, "alienSpacingX");
        requirePositive(alienSpacingY, "alienSpacingY");
        requirePositive(formationTop, "formationTop");
        requirePositive(formationBaseSpeed, "formationBaseSpeed");
        requirePositive(maxSpeedFactor, "maxSpeedFactor");
        requirePositive(waveSpeedIncrease, "waveSpeedIncrease");
        requirePositive(dropStep, "dropStep");
        requirePositive(lives, "lives");
        requirePositive(invulnerability, "invulnerability");
        requirePositive(waveBonus, "waveBonus");
        requirePositive(explosionDuration, "explosionDuration");
        requirePositive(waveBannerDuration, "waveBannerDuration");
        rowPoints = List.copyOf(rowPoints);
        if (rowPoints.size() != rows) {
            throw new IllegalArgumentException("rowPoints debe tener " + rows + " valores");
        }
    }

    public static GameConfig defaults() {
        return new GameConfig(
                800, 600,
                48, 24, 24, 400,
                0.35, 3, 4, 12, 600,
                250, 1.0,
                4, 7, 40, 28, 20, 16, 80,
                40, 3.0, 0.10, 24,
                3, 2.0,
                List.of(10, 20, 30, 40), 100,
                0.4, 1.5);
    }

    private static void requirePositive(double value, String name) {
        if (!(value > 0)) {
            throw new IllegalArgumentException(name + " debe ser > 0");
        }
    }
}
