# Space Invaders

Clon de Space Invaders en Java 21 + JavaFX 21 (Maven). Interfaz en español.

## Requisitos

- JDK 21 (con `jpackage` para el empaquetado)
- Maven 3.9+

## Comandos

| Acción | Comando |
|--------|---------|
| Pruebas, ArchUnit y cobertura JaCoCo ≥ 85 % en `domain` | `mvn verify` |
| Ejecutar el juego | `mvn javafx:run` |
| Empaquetar app-image en `target/dist` | `mvn -Ppackage -DskipTests package` |

## Controles

| Tecla / ratón | Acción |
|---------------|--------|
| ← / → o A / D | Mover la nave |
| Ratón | Mover la nave (sigue al cursor) |
| Espacio o clic | Disparar (máx. 3 balas, 350 ms entre disparos) |
| Enter o clic | Jugar / continuar tras el fin de partida |
| P o Esc | Pausa |
| M | Silenciar / activar sonido |

## Récord

Se guarda en `~/.space-invaders/highscore.properties` (clave `highscore`). Si el archivo falta o está corrupto, el récord es 0.

## Estructura

`domain` (lógica pura, sin JavaFX), `ui` (render y entrada), `audio`, `persistence`. Las reglas se validan con ArchUnit.

## Créditos

Sprites y sonidos originales generados con `tools/generate_assets.py`. Ver [CREDITS.md](CREDITS.md).
