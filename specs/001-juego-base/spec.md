# Especificación: Juego base estilo Space Invaders

**Rama**: `001-juego-base` | **Estado**: Borrador

Videojuego de escritorio para un jugador. Esta spec describe solo el comportamiento
(qué y por qué), sin decisiones de tecnología. Interfaz en español.

**Fuera de alcance (v1)**: multijugador, power-ups, remapeo de controles (v2).

## Clarifications

### Sesión 2026-12-08

| ID | Duda | Decisión acordada |
|----|------|-------------------|
| D1 | ¿Motor de juego o JavaFX puro? | JavaFX puro (Canvas); sin LibGDX en v1 |
| D2 | ¿Cómo avanza el tiempo? | Paso fijo de 1/60 s con acumulador; el render lee el último estado |
| D3 | ¿Control de la nave? | Teclado (flechas/A-D) y ratón (X del cursor); dispara con espacio o clic |
| D4 | ¿Cadencia de disparo? | 350 ms de cooldown; máximo 3 balas propias en pantalla |
| D5 | ¿Tamaño de la formación? | 4 filas × 7 columnas; configurable en `GameConfig` |
| D6 | ¿Dificultad creciente? | Velocidad según enemigos vivos (hasta 3×) y +10 % por oleada |
| D7 | ¿Puntos? | 10/20/30/40 por fila (de abajo a arriba) + 100 por oleada sin perder vidas |
| D8 | ¿Vidas? | 3 vidas; 2 s de invulnerabilidad tras recibir un impacto |
| D9 | ¿Colisiones? | Hitboxes rectangulares AABB; sin colisión píxel a píxel |
| D10 | ¿Estética? | Pixel art, escalado sin suavizado, parallax de 2 capas de estrellas |
| D11 | ¿Audio? | Efectos cortos con `AudioClip`; sin música en v1; opción de silenciar (tecla M) |
| D12 | ¿Persistencia? | Solo el récord, en `~/.space-invaders/highscore.properties` |

## Historias de usuario

### H1 – Mover la nave y disparar con cooldown (P1)
Como jugador, muevo la nave horizontalmente en la parte inferior con teclado o ratón y
disparo hacia arriba, con un tiempo mínimo entre disparos.

**Prueba independiente**: con una nave y sin enemigos se puede mover y disparar.

**Escenarios**
1. **Dado** la nave en pantalla, **Cuando** pulso izquierda/derecha, **Entonces** se mueve horizontalmente a velocidad constante.
2. **Dado** la nave en pantalla, **Cuando** muevo el ratón, **Entonces** la nave sigue su posición horizontal con el mismo resultado que el teclado.
3. **Dado** la nave en un borde, **Cuando** sigo empujando hacia fuera, **Entonces** no sale del área de juego.
4. **Dado** que acabo de disparar, **Cuando** vuelvo a disparar antes de que termine el tiempo mínimo, **Entonces** no se crea un nuevo disparo.
5. **Dado** que ha pasado el tiempo mínimo, **Cuando** disparo, **Entonces** sale una bala hacia arriba y desaparece al salir por arriba.

### H2 – Formación de ovnis (P1)
Veo una formación de ovnis que se desplaza de lado, baja una fila al llegar al borde y se
acelera cuando quedan menos.

**Prueba independiente**: la formación se comporta sin intervención del jugador.

**Escenarios**
1. **Dado** una formación completa, **Cuando** transcurre el tiempo, **Entonces** se desplaza lateralmente.
2. **Dado** que un ovni alcanza el borde, **Cuando** se mueve el siguiente paso, **Entonces** toda la formación baja una fila e invierte la dirección.
3. **Dado** que quedan menos ovnis, **Cuando** comparo con antes, **Entonces** la formación se mueve más rápido.

### H3 – Colisión bala–ovni (P1)
Destruyo ovnis con mis disparos, gano puntos según su fila y veo una explosión.

**Escenarios**
1. **Dado** una bala mía que toca un ovni, **Cuando** se detecta la colisión, **Entonces** el ovni y la bala desaparecen.
2. **Dado** un ovni destruido, **Cuando** ocurre, **Entonces** se suman puntos según su fila (filas superiores valen más).
3. **Dado** un ovni destruido, **Cuando** ocurre, **Entonces** se muestra una explosión breve en su posición.

### H4 – Disparos enemigos, vidas e invulnerabilidad (P1)
Recibo disparos enemigos aleatorios; al ser alcanzado pierdo una vida y quedo invulnerable un instante.

**Escenarios**
1. **Dado** ovnis vivos, **Cuando** pasa el tiempo, **Entonces** disparan de forma aleatoria hacia abajo.
2. **Dado** un disparo enemigo que alcanza mi nave, **Cuando** no soy invulnerable, **Entonces** pierdo una vida y empiezo un periodo de invulnerabilidad.
3. **Dado** que soy invulnerable, **Cuando** me alcanza otro disparo, **Entonces** no pierdo vida.
4. **Dado** que termina la invulnerabilidad, **Cuando** me alcanza un disparo, **Entonces** pierdo una vida.

### H5 – Fin de partida y oleadas (P2)
Pierdo si me quedo sin vidas o si los ovnis llegan a mi altura; supero una oleada eliminando
a todos los ovnis y paso a otra más difícil.

**Escenarios**
1. **Dado** que me queda una vida, **Cuando** me alcanzan, **Entonces** termina la partida y se muestra "Fin de partida".
2. **Dado** que un ovni llega a la altura de mi nave, **Cuando** ocurre, **Entonces** termina la partida aunque me queden vidas.
3. **Dado** que elimino a todos los ovnis, **Cuando** ocurre, **Entonces** empieza una nueva oleada con mayor dificultad (más velocidad y/o más disparos enemigos), conservando puntos y vidas.

### H6 – HUD, animaciones y sonidos (P2)
Veo arriba la puntuación y las vidas restantes, animaciones (explosión, propulsor, fondo con
parallax) y oigo sonidos de disparo, explosión y pérdida de vida.

**Escenarios**
1. **Dado** una partida en curso, **Cuando** cambia la puntuación o las vidas, **Entonces** el HUD superior se actualiza al instante.
2. **Dado** una explosión o el movimiento de la nave, **Cuando** ocurren, **Entonces** se ven sus animaciones sin parpadeos a más de 3 Hz.
3. **Dado** un disparo, una explosión o la pérdida de una vida, **Cuando** ocurren, **Entonces** suena el efecto correspondiente.

### H7 – Menú, pausa y récord persistente (P3)
Desde un menú inicio una partida; puedo pausar en cualquier momento y mi récord se conserva
entre sesiones.

**Escenarios**
1. **Dado** el menú, **Cuando** elijo "Jugar", **Entonces** empieza una partida nueva.
2. **Dado** una partida en curso, **Cuando** pulso pausa, **Entonces** el juego se congela y puedo reanudar.
3. **Dado** que termino con una puntuación mayor que el récord, **Cuando** acaba la partida, **Entonces** el récord se actualiza y sigue ahí al reabrir el juego.

## Casos límite
- Ratón fuera de la ventana o más allá de los bordes: la nave se queda en el límite.
- Teclado y ratón a la vez: manda la última entrada recibida, sin saltos bruscos.
- Bala mía y bala enemiga que se cruzan: ambas se destruyen o se ignoran de forma coherente y documentada.
- Una bala toca dos ovnis a la vez: solo destruye uno.
- Quedar un único ovni: velocidad máxima de la formación, sin errores.
- Última vida perdida a la vez que se elimina el último ovni: gana la partida en curso solo si el jugador sigue vivo; si no, game over.
- Pausar durante la invulnerabilidad o el cooldown: los temporizadores no avanzan.
- Archivo de récord ausente o corrupto: se trata como récord 0 sin fallar.

## Requisitos funcionales
- **FR-001**: El sistema DEBE permitir mover la nave horizontalmente con teclado y con ratón, con el mismo resultado.
- **FR-002**: La nave NO DEBE salir nunca del área de juego.
- **FR-003**: El sistema DEBE permitir disparar hacia arriba (espacio o clic) con 350 ms de cooldown y un máximo de 3 balas propias en pantalla (D4).
- **FR-004**: La formación de 4 filas × 7 columnas (D5) DEBE moverse lateralmente y bajar una fila al llegar a un borde.
- **FR-005**: La velocidad de la formación DEBE aumentar al disminuir el número de ovnis, hasta 3× (D6).
- **FR-006**: Una bala del jugador que toque un ovni DEBE destruir ambos y mostrar una explosión.
- **FR-007**: Los puntos por ovni DEBEN ser 10/20/30/40 según la fila (de abajo a arriba), más 100 por oleada completada sin perder vidas (D7).
- **FR-008**: Los ovnis DEBEN disparar de forma aleatoria hacia abajo.
- **FR-009**: Un disparo enemigo que alcance la nave DEBE restar una vida (3 iniciales) y activar 2 s de invulnerabilidad (D8).
- **FR-010**: Durante la invulnerabilidad la nave NO DEBE perder vidas.
- **FR-011**: La partida DEBE terminar al quedarse sin vidas o cuando un ovni llegue a la altura de la nave.
- **FR-012**: Al eliminar todos los ovnis DEBE iniciarse una oleada con +10 % de velocidad respecto a la anterior (D6).
- **FR-013**: El sistema DEBE mostrar arriba la puntuación y las vidas restantes.
- **FR-014**: El sistema DEBE mostrar animaciones de explosión, propulsor y fondo con parallax, sin destellos a más de 3 Hz.
- **FR-015**: El sistema DEBE reproducir efectos cortos de disparo, explosión y pérdida de vida, sin música, con opción de silenciar (tecla M) (D11).
- **FR-016**: El sistema DEBE ofrecer un menú inicial y una pausa disponible en todo momento de la partida.
- **FR-017**: El sistema DEBE conservar solo el récord entre sesiones, en `~/.space-invaders/highscore.properties` (D12).
- **FR-018**: Todos los textos de la interfaz DEBEN estar en español.
- **FR-019**: Todos los valores de equilibrio (velocidades, cooldown, vidas, puntos, invulnerabilidad, dificultad) DEBEN ser configurables en un único lugar.
- **FR-020**: La simulación DEBE avanzar con paso fijo de 1/60 s (acumulador) y ser reproducible con la misma semilla aleatoria y la misma secuencia de entradas (D2).
- **FR-021**: Las colisiones DEBEN usar hitboxes rectangulares AABB (D9).
- **FR-022**: El estilo DEBE ser pixel art con escalado sin suavizado y parallax de 2 capas de estrellas (D10).

## Entidades clave
- **Nave**: posición horizontal, vidas, estado de invulnerabilidad, cooldown de disparo.
- **Ovni**: fila, columna, posición, vivo/destruido.
- **Formación**: conjunto de ovnis, dirección, velocidad.
- **Bala**: origen (jugador/enemigo), posición, velocidad.
- **Partida**: puntuación, oleada, estado (menú, jugando, pausa, fin), récord.

## Criterios de éxito
- **SC-001**: El juego mantiene 60 FPS estables en un equipo de gama media durante una oleada completa.
- **SC-002**: Un jugador nuevo inicia una partida en menos de 10 s desde la apertura, sin instrucciones externas.
- **SC-003**: La respuesta de la nave a una entrada se percibe en menos de 100 ms.
- **SC-004**: El 100 % de las reglas de colisión, puntuación, dificultad y vidas están cubiertas por pruebas automáticas.
- **SC-005**: Con la misma semilla y entradas, dos partidas producen exactamente la misma puntuación y estado final.
- **SC-006**: Tras cerrar y reabrir el juego, el récord anterior se muestra en el 100 % de los casos.
- **SC-007**: Ninguna animación supera 3 destellos por segundo.
- **SC-008**: Una oleada es jugable de principio a fin (ganable y perdible) sin errores ni bloqueos.

## Supuestos
- Un solo jugador, una sola pantalla, plataforma de escritorio.
- Los controles son fijos en v1; el remapeo llega en v2.
- Los assets (imágenes y sonidos) con licencias compatibles, registradas en `CREDITS.md`.
