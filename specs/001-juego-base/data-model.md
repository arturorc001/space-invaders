# Modelo de datos (paquete `domain`)

## GameConfig (record)
Único lugar de equilibrio: `width`, `height`, `playerSpeed`, `shootCooldown=0.35`, `maxPlayerBullets=3`,
`playerBulletSpeed`, `enemyBulletSpeed`, `enemyFireInterval`, `rows=4`, `cols=7`, `alienSpacing`,
`formationBaseSpeed`, `maxSpeedFactor=3.0`, `waveSpeedIncrease=0.10`, `dropStep`, `lives=3`,
`invulnerability=2.0`, `rowPoints={10,20,30,40}`, `waveBonus=100`, `explosionDuration`, hitbox sizes.
Validación: valores > 0; `rowPoints.length == rows`.

## GameState (enum)
`MENU → PLAYING ⇄ PAUSED`; `PLAYING → GAME_OVER → MENU/PLAYING`.

## Game (agregado raíz)
Campos: `state`, `score`, `highScore`, `wave`, `player`, `formation`, `playerBullets`, `enemyBullets`,
`explosions`, `events`, `livesLostThisWave`.
`update(double dt, InputState in)`: orden fijo → pausa/estado, jugador, formación, balas, disparos enemigos,
colisiones, puntuación, fin/oleada. Emite `GameEvent`.

## Player
`x`, `y`, `lives`, `invulnerableRemaining`, `cooldownRemaining`. Invariante: `0 ≤ x ≤ width − w`.

## Formation
`aliens` (rows×cols), `direction (±1)`, `aliveCount`, `speed()`. Baja `dropStep` al tocar borde e invierte.

## Alien
`row`, `col`, `x`, `y`, `alive`. Puntos según `row` (fila inferior = 0 → 10).

## Bullet
`owner (PLAYER|ENEMY)`, `x`, `y`, `vy`, `active`. Pool/lista con eliminación por lotes.

## Explosion
`x`, `y`, `elapsed`; activa mientras `elapsed < explosionDuration`.

## InputState (record)
`moveDir (-1,0,1)`, `targetX (OptionalDouble/NaN)`, `fire`, `pausePressed`, `startPressed`.

## GameEvent (sealed interface)
`ShotFired`, `AlienKilled(row)`, `PlayerHit`, `WaveCleared(bonus)`, `GameOver`.

## Servicios
- `CollisionService`: AABB `overlaps(a,b)`; bala jugador↔ovni (una baja por bala), bala enemiga↔nave, ovni↔altura nave.
- `ScoreService`: puntos por fila, bonus de oleada limpia.
- `WaveService`: construye formación, `speedMultiplier(wave)=1.1^(wave−1)`, `speedFactor(alive,total)`.
- `RandomSource`: `nextDouble()`, `nextInt(bound)`.

## Fuera de domain
`HighScoreStore` (Properties, clave `highscore`), `SoundPlayer`, `SpriteAtlas`.
