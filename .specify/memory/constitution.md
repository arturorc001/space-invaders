# Constitución de space-invaders

Principios que toda spec, plan y tarea deben respetar.

## 1. Calidad
- Cobertura mínima del 85 % en el paquete `domain`.
- TDD en las reglas de juego: colisiones, puntuación, dificultad y vidas (test primero).
- Stack de pruebas: JUnit 5 + AssertJ.

## 2. Separación
- `domain` es Java puro: no importa `javafx.*`.
- `ui` solo lee el estado del dominio y envía comandos de entrada.
- Un test ArchUnit lo verifica y debe pasar siempre.

## 3. Determinismo
- Paso fijo de 1/60 s (60 UPS), independiente del monitor.
- El tiempo (`dt`) y el azar (`RandomSource`) se inyectan.
- Prohibido leer el reloj del sistema (`System.currentTimeMillis`, `nanoTime`, `Instant.now`…) dentro de `domain`.

## 4. Configuración
- Todos los valores de equilibrio del juego viven en `GameConfig`; no hay números mágicos en las reglas.

## 5. Rendimiento
- 60 FPS estables en un equipo medio.
- Sin asignaciones de objetos innecesarias en el bucle: reutilizar objetos o usar listas con eliminación por lotes.

## 6. Entrada
- Teclado y ratón producen el mismo resultado.
- La nave nunca sale del área de juego.

## 7. Accesibilidad y comodidad
- Controles remapeables en v2.
- Pausa siempre disponible.
- Sin parpadeos ni destellos a más de 3 Hz (fotosensibilidad).

## 8. Simplicidad (YAGNI)
- Sin motor de juegos ni dependencias de red en v1.
- Sin base de datos: el récord local se guarda con `java.util.Properties`.

## 9. Convenciones
- Paquetes por responsabilidad.
- `record` e interfaces `sealed` en `domain`.
- Nombres de assets en kebab-case.
- Licencias de los assets registradas en `CREDITS.md`.
