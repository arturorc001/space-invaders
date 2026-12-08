# Research: Juego base

No quedan `NEEDS CLARIFICATION`. Decisiones técnicas:

| # | Decisión | Justificación | Alternativas |
|---|----------|---------------|--------------|
| 1 | Java 21 + Maven un módulo, JavaFX 21 vía `javafx-maven-plugin` | Entrada del usuario; LTS con `record`/`sealed` | Gradle, multi-módulo (YAGNI) |
| 2 | Bucle: `AnimationTimer` con acumulador, paso 1/60 s; límite de 0,25 s por frame (anti "espiral de la muerte"); el render lee el último estado | D2, constitución 3 | Interpolación (no necesaria en v1) |
| 3 | `Game.update(dt, InputState)` con `dt` fijo; `RandomSource` inyectado (impl. `SeededRandomSource` sobre `java.util.Random` fuera de `domain`, o en `domain` sin reloj) | SC-005 determinismo | `Random` directo (no inyectable) |
| 4 | Entrada unificada: `InputHandler` mantiene `moveAxis` (teclado) o `targetX` (ratón); gana el último evento recibido; la nave se mueve hacia `targetX` a la misma velocidad máxima (sin saltos) | FR-001, caso límite teclado+ratón | Teletransporte al cursor (salto brusco) |
| 5 | Colisión AABB; bala jugador vs bala enemiga: **se ignoran** (se cruzan) – documentado | Caso límite, simplicidad | Destrucción mutua |
| 6 | Una bala solo destruye el primer ovni impactado (se consume) | Caso límite | — |
| 7 | Fin de partida: si vidas = 0 en el mismo tick que el último ovni muere → `GAME_OVER` (se evalúa antes que la oleada) | Caso límite | — |
| 8 | Velocidad de formación = base × (1 + 2·(1 − vivos/total)) → 1× a 3× con 1 vivo ≈ máx.; × 1,1^(oleada−1) | D6, FR-005/012 | Pasos discretos clásicos |
| 9 | Puntos: `ScoreService` fila inferior=10 … superior=40; bonus 100 si oleada sin perder vida | D7 | — |
| 10 | Pausa: `GameState.PAUSED` hace que `update` no avance temporizadores | Caso límite pausa | — |
| 11 | Sprites: pixel art en PNG, `setImageSmoothing(false)`; `SpriteAtlas` carga una hoja y recorta regiones; parallax 2 capas procedurales/desplazamiento | D10, FR-022 | Dibujo vectorial |
| 12 | Audio: `AudioClip` precargado por efecto; mute con M en `SoundPlayer`; `ui` traduce `GameEvent` → sonido | D11 | `MediaPlayer` (latencia) |
| 13 | Récord: `HighScoreStore` carga/guarda `Properties`; ausente/corrupto → 0 sin excepción | D12 | JSON/BD (prohibido por constitución) |
| 14 | Calidad: JUnit5 + AssertJ + JaCoCo (check ≥ 0.85 solo paquete `domain`) + ArchUnit | Constitución 1, 2 | — |
| 15 | ArchUnit: `domain` sin `javafx..`/`ui..`/`audio..`/`persistence..`; sin `System.currentTimeMillis/nanoTime`, `Instant.now`, `LocalDateTime.now` | Constitución 2, 3 | Revisión manual |
| 16 | Empaquetado: `jpackage` (perfil Maven o script) con `--module-path` de JavaFX y `--add-modules javafx.controls,javafx.media` | Entrada del usuario | `jlink` manual |
| 17 | Sin destellos: explosión de ~0,4 s con 3 frames, sin parpadeo de invulnerabilidad >3 Hz (parpadeo a 2,5 Hz) | FR-014, SC-007 | — |
