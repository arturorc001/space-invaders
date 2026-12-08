# Tasks: Juego base estilo Space Invaders

**Input**: `specs/001-juego-base/` (plan.md, spec.md, data-model.md, contracts/, research.md, quickstart.md)
**Tests**: TDD en reglas de dominio (constitución §1): el test va primero y debe fallar (rojo) antes de implementar.

Paquete base: `com.spaceinvaders` → `src/main/java/com/spaceinvaders/` (main) y `src/test/java/com/spaceinvaders/` (test). Abreviado `main/` y `test/` abajo.
Formato: `- [ ] ID [P] [Historia] Descripción con ruta`. `[P]` = paralelizable (ficheros distintos, sin dependencia pendiente).

## Fase 1 - Setup

- [ ] T001 Crear `pom.xml` (Java 21, JavaFX 21 controls+media con `javafx-maven-plugin`, JUnit 5, AssertJ, ArchUnit, JaCoCo con umbral 0.85 solo en `com.spaceinvaders.domain`) y `main/App.java` que abre una ventana JavaFX vacía en español ("Space Invaders")
- [ ] T002 [P] Crear `main/domain/GameConfig.java` (record con todos los valores de equilibrio de data-model.md: cooldown 0.35, maxPlayerBullets 3, rows 4, cols 7, dropStep 24, lives 3, invulnerability 2.0, rowPoints {10,20,30,40}, waveBonus 100, maxSpeedFactor 3.0, waveSpeedIncrease 0.10; validación >0 y `rowPoints.length == rows`; método `defaults()`) y `test/architecture/ArchitectureTest.java` (ArchUnit: `domain` no depende de `javafx..`, `ui..`, `audio..`, `persistence..` ni usa `System.currentTimeMillis/nanoTime`, `Instant.now`, `LocalDateTime.now`)
- [ ] T003 [P] Crear `src/main/resources/sprites/` con sprites provisionales (PNG de rectángulos de color, nombres kebab-case: `player.png`, `alien-row-0.png`…`alien-row-3.png`, `bullet-player.png`, `bullet-enemy.png`) y `CREDITS.md` en la raíz (tabla asset/autor/licencia)

## Fase 2 - Fundacional (bloquea todas las historias)

- [ ] T004 Crear `main/ui/GameLoop.java` (`AnimationTimer` con acumulador, paso fijo 1/60 s, tope de 0.25 s por frame; la lógica de acumulación en un método puro sin JavaFX, p. ej. `int stepsFor(long deltaNanos)`) y `test/ui/GameLoopAccumulatorTest.java` (frames largos, cortos y tope)
- [ ] T005 Crear en `main/domain/`: `Game.java` (`update(dt, InputState)`, getters del contrato domain-api.md, `drainEvents()`), `GameState.java` (MENU, PLAYING, PAUSED, GAME_OVER), `InputState.java` (record), `GameEvent.java` (sealed interface + records `ShotFired`, `AlienHit`, `PlayerHit`, `WaveCleared`, `GameOver`), `RandomSource.java`; y `test/domain/SequenceRandomSource.java` (implementación determinista para tests)
- [ ] T006 [P] Crear `main/ui/Renderer.java` (limpia el Canvas, `setImageSmoothing(false)`, escala entera, dibuja fondo) y `main/ui/SpriteAtlas.java` (carga de sprites de T003); conectar `App` → `GameLoop` → `Renderer`

**Checkpoint**: ventana con bucle fijo y fondo; `mvn verify` pasa.

## Fase 3 - Historia 1: Nave y disparo (P1) 🎯 MVP

**Objetivo**: mover la nave (teclado/ratón) y disparar con cooldown. **Prueba independiente**: sin enemigos se mueve y dispara (spec H1).

- [ ] T007 [US1] Test (rojo) en `test/domain/PlayerTest.java` y `test/domain/GameShootingTest.java`: la nave no sale del área (FR-002); cooldown de 350 ms (FR-003); máximo 3 balas propias; la bala desaparece al salir por arriba; teclado y ratón (`targetX`) dan el mismo resultado; el cooldown no avanza en PAUSED
- [ ] T008 [US1] Crear `main/domain/Player.java` (x, y, lives, invulnerableRemaining, cooldownRemaining; invariante `0 ≤ x ≤ width − w`) y `main/domain/Bullet.java` (owner PLAYER/ENEMY, x, y, vy, active); integrar en `Game.update` (movimiento, disparo, balas con eliminación por lotes, evento `ShotFired`)
- [ ] T009 [P] [US1] Crear `main/ui/InputHandler.java` (←/→, A/D, ratón X, espacio/clic → `InputState`; gana la última entrada, sin saltos) y dibujar la nave y balas en `Renderer.java`

## Fase 4 - Historia 2: Formación de ovnis (P1)

**Prueba independiente**: la formación se comporta sin intervención (spec H2). Depende de US1 (Game/Renderer).

- [ ] T010 [US2] Test (rojo) en `test/domain/FormationTest.java`: ida y vuelta, descenso de 24 px (`dropStep`) al tocar borde e inversión de dirección, velocidad según vivos hasta 3× (FR-005), un único ovni = velocidad máxima sin errores
- [ ] T011 [US2] Crear `main/domain/Formation.java` y `main/domain/Alien.java` (4×7 de `GameConfig`, fila, col, x, y, alive) e integrar en `Game.update`
- [ ] T012 [P] [US2] Dibujar los ovnis por fila en `main/ui/Renderer.java`

## Fase 5 - Historia 3: Colisión y puntos (P1)

**Prueba independiente**: una bala destruye un ovni, suma puntos y explota (spec H3).

- [ ] T013 [US3] Test (rojo) en `test/domain/CollisionServiceTest.java` y `test/domain/ScoreServiceTest.java`: AABB (borde tocando/no tocando), puntos 10/20/30/40 de abajo a arriba, una bala destruye solo un ovni (sin doble conteo), bala jugador y bala enemiga se ignoran
- [ ] T014 [US3] Crear `main/domain/CollisionService.java` y `main/domain/ScoreService.java`; emitir evento `AlienHit` (ALIEN_HIT) y crear `Explosion` en `Game.update`
- [ ] T015 [P] [US3] Crear `main/domain/Explosion.java` y animación de explosión (3 frames, ~0.4 s, sin destellos >3 Hz) y HUD de puntuación de 10 dígitos en `main/ui/Renderer.java`

## Fase 6 - Historia 4: Enemigos y vidas (P1)

**Prueba independiente**: los ovnis disparan, la nave pierde vidas y queda invulnerable (spec H4).

- [ ] T016 [US4] Test (rojo) en `test/domain/EnemyFireTest.java` y `test/domain/LivesTest.java` con `SequenceRandomSource`: disparos solo desde el ovni más bajo de cada columna; impacto resta una vida; 2 s de invulnerabilidad (FR-009/010); sin pérdida durante invulnerabilidad y sí al terminar; pausa congela el temporizador
- [ ] T017 [US4] Implementar en `main/domain/Game.java` y `Player.java` los disparos enemigos (vía `RandomSource`, `enemyFireInterval` de `GameConfig`), impacto en la nave, invulnerabilidad y evento `PlayerHit`
- [ ] T018 [P] [US4] HUD de vidas y parpadeo de la nave invulnerable (≤ 2.5 Hz) en `main/ui/Renderer.java`

## Fase 7 - Historia 5: Fin de partida y oleadas (P2)

**Prueba independiente**: partida ganable y perdible (spec H5).

- [ ] T019 [US5] Test (rojo) en `test/domain/WaveServiceTest.java` y `test/domain/GameOverTest.java`: GAME_OVER por vidas 0 y por invasión (ovni a la altura de la nave); oleada+1 con ×1.1 de velocidad conservando puntos y vidas; bonus +100 solo sin perder vidas; vidas 0 y último ovni en el mismo tick ⇒ GAME_OVER
- [ ] T020 [US5] Crear `main/domain/WaveService.java` (`speedMultiplier(wave) = 1.1^(wave−1)`, construcción de formación) y las transiciones de `GameState`/`WaveCleared`/`GameOver` en `Game.java`
- [ ] T021 [P] [US5] Pantallas "Fin de partida" y "¡Oleada superada!" (textos en español) en `main/ui/Renderer.java`

## Fase 8 - Historia 6: Pulido visual y sonoro (P2)

**Prueba independiente**: HUD, animaciones y sonidos de disparo/explosión/vida (spec H6).

- [ ] T022 [US6] Sustituir sprites provisionales por reales (registrar licencias en `CREDITS.md`), propulsor animado y parallax de 2 capas de estrellas en `main/ui/Renderer.java` y `SpriteAtlas.java`; crear `main/audio/SoundPlayer.java` (`AudioClip` precargados en `src/main/resources/sounds/` kebab-case, mute con tecla M) y enlazar `GameEvent` → sonido en `ui/GameLoop.java`

## Fase 9 - Historia 7: Menú, pausa y récord (P3)

**Prueba independiente**: menú → jugar → pausa → récord persistente (spec H7).

- [ ] T023 [US7] Test (rojo) `test/persistence/HighScoreStoreTest.java` (`@TempDir`: ausente, corrupto, negativo ⇒ 0; guardar/recargar; solo guarda si supera) según contracts/persistence-format.md; crear `main/persistence/HighScoreStore.java`; menú ("Jugar"), pausa (P/Esc, siempre disponible) y actualización del récord en `Game.java`, `ui/InputHandler.java`, `ui/Renderer.java` y `App.java`

## Fase 10 - Cierre

- [ ] T024 Test de determinismo `test/domain/DeterminismTest.java` (misma semilla + mismas entradas ⇒ misma puntuación y estado final, SC-005) y verificar cobertura JaCoCo ≥ 85 % en `domain` con `mvn verify`
- [ ] T025 [P] Medir rendimiento: 60 FPS estables durante una oleada y revisar `Renderer`/`Game` para evitar asignaciones por frame (constitución §5)
- [ ] T026 [P] Crear `README.md` (requisitos, `mvn verify`, `mvn javafx:run`, controles, créditos)
- [ ] T027 Perfil Maven `package` con `jpackage` (`--add-modules javafx.controls,javafx.media`, salida `target/dist`) y verificar el empaquetado
- [ ] T028 Partida de aceptación manual siguiendo `specs/001-juego-base/quickstart.md` (oleada ganable y perdible, récord persistente, sin destellos >3 Hz)

## Dependencias

- Fase 1 → Fase 2 → historias. T003 y T002 en paralelo tras T001; T006 en paralelo con T004/T005.
- US1 (T007–T009) → US2 → US3 → US4 → US5 (orden de P1 a P2) porque comparten `Game.java` y `Renderer.java`; US6 y US7 dependen de US5 (eventos y estados), y US6 ‖ US7 pueden ir en paralelo si se separan `audio/` y `persistence/`.
- Dentro de cada historia: test (rojo) → implementación de dominio → render [P].
- Cierre (T024–T028) tras todas las historias; T025 ‖ T026.

## Paralelismo

- Setup: T002 ‖ T003
- Fundacional: T006 ‖ (T004, T005)
- Por historia: la tarea de render/UI `[P]` (T009, T012, T015, T018, T021) se ejecuta junto a la de dominio solo cuando el test y la API de dominio están definidos.

## Estrategia

MVP = Fases 1–3 (US1). Luego incrementos P1 (US2–US4), P2 (US5–US6) y P3 (US7); validar cada historia con su prueba independiente antes de pasar a la siguiente.
