# Implementation Plan: Juego base estilo Space Invaders

**Branch**: `001-juego-base` | **Date**: 2026-12-08 | **Spec**: [spec.md](spec.md)

**Input**: Feature specification from `/specs/001-juego-base/spec.md`

## Summary

Videojuego de escritorio para un jugador. Dominio en Java puro y determinista (paso fijo 1/60 s,
`RandomSource` inyectado) con un agregado raíz `Game`; capa `ui` JavaFX (Canvas + `AnimationTimer`
con acumulador) que solo lee estado y envía un `InputState`; audio con `AudioClip`; récord con
`java.util.Properties`. Empaquetado con `jpackage`.

## Technical Context

**Language/Version**: Java 21
**Primary Dependencies**: JavaFX 21 (`javafx-controls`, `javafx-media`; Canvas, AnimationTimer, AudioClip)
**Storage**: Archivo `~/.space-invaders/highscore.properties` (`java.util.Properties`)
**Testing**: JUnit 5 + AssertJ (domain), ArchUnit (regla de dependencias), JaCoCo (≥ 85 % en `domain`)
**Target Platform**: Escritorio (Windows/Linux/macOS); JDK 21 con `jpackage`
**Project Type**: desktop-app, Maven de un solo módulo
**Performance Goals**: 60 FPS / 60 UPS estables; sin asignaciones innecesarias en el bucle
**Constraints**: `domain` sin `javafx.*` ni lectura del reloj; sin motor de juegos ni red; textos en español
**Scale/Scope**: 1 jugador, 1 pantalla, formación 4×7 (28 ovnis), ≤ 3 balas propias

## Constitution Check

| Principio | Cumplimiento | Estado |
|-----------|--------------|--------|
| 1 Calidad (TDD, 85 %, JUnit5+AssertJ) | JaCoCo con umbral 0.85 en `domain`; tareas con test primero | OK |
| 2 Separación | ArchUnit: `domain` no depende de `javafx..`, `ui`, `audio`, `persistence` | OK |
| 3 Determinismo | `update(dt, input)` con dt fijo; `RandomSource` inyectado; ArchUnit prohíbe `System`/`Instant`/`Random` en `domain` | OK |
| 4 Configuración | Todo en `GameConfig` (record) | OK |
| 5 Rendimiento | Listas con eliminación por lotes, pools de balas/explosiones, sin `new` por frame en Renderer | OK |
| 6 Entrada | `InputHandler` unifica teclado y ratón en `InputState` (última entrada gana) | OK |
| 7 Accesibilidad | Pausa siempre; animaciones ≤ 3 Hz | OK |
| 8 YAGNI | Sin BD/red/motor; `Properties` | OK |
| 9 Convenciones | Paquetes por responsabilidad; `record` y `sealed` en domain; assets kebab-case; `CREDITS.md` | OK |

Sin violaciones. Re-evaluado tras Phase 1: sin cambios.

## Project Structure

### Documentation

```text
specs/001-juego-base/
├── plan.md
├── research.md
├── data-model.md
├── quickstart.md
├── contracts/
│   ├── domain-api.md
│   └── persistence-format.md
└── tasks.md          # /speckit-tasks
```

### Source Code

```text
pom.xml
CREDITS.md
src/main/java/com/spaceinvaders/
├── App.java                      # JavaFX Application, menú/pausa/escenas
├── domain/
│   ├── Game.java                 # agregado raíz: update(dt, InputState)
│   ├── InputState.java           # record (moveAxis|targetX, fire, pause...) puro
│   ├── Player.java  Formation.java  Alien.java  Bullet.java  Explosion.java
│   ├── GameConfig.java           # record
│   ├── GameState.java            # enum MENU, PLAYING, PAUSED, GAME_OVER
│   ├── GameEvent.java            # sealed interface + records (ShotFired, AlienKilled, PlayerHit...)
│   ├── CollisionService.java  ScoreService.java  WaveService.java
│   └── RandomSource.java         # interfaz
├── ui/
│   ├── GameLoop.java  InputHandler.java  Renderer.java  SpriteAtlas.java
├── audio/SoundPlayer.java
└── persistence/HighScoreStore.java
src/main/resources/{sprites,sounds}/   # kebab-case
src/test/java/com/spaceinvaders/
├── domain/                       # JUnit5 + AssertJ
└── architecture/ArchitectureTest.java
```

**Structure Decision**: un módulo Maven, paquetes por responsabilidad. `ui`, `audio` y
`persistence` dependen de `domain`; `domain` no depende de nadie. El dominio emite
`GameEvent`s (lista reutilizada) que `ui` entrega a `SoundPlayer`, evitando que el dominio conozca el audio.

## Complexity Tracking

Sin violaciones; no aplica.
