# Quickstart: validación

**Requisitos**: JDK 21, Maven 3.9+.

1. Pruebas y reglas de arquitectura (incluye ArchUnit y umbral JaCoCo ≥ 85 % en `domain`):
   `mvn verify` → esperado: BUILD SUCCESS.
2. Ejecutar el juego: `mvn javafx:run` → aparece el menú en español; "Jugar" inicia en < 10 s (SC-002).
3. Escenarios manuales (ver [spec.md](spec.md)): mover con ←/→, A/D y ratón; disparar (espacio/clic, máx. 3 balas, 350 ms);
   destruir ovnis (puntos 10–40); perder vida (2 s invulnerable); P pausa; M silencia; completar una oleada.
4. Récord: terminar con puntuación alta, cerrar, reabrir → se muestra el récord
   (formato en [contracts/persistence-format.md](contracts/persistence-format.md)). Borrar/corromper el archivo → récord 0, sin fallo.
5. Determinismo: test que ejecuta dos `Game` con misma semilla y entradas y compara puntuación/estado (SC-005).
6. Empaquetado: `mvn package` y luego `jpackage` (perfil `package`) → instalador/app-image en `target/dist`.
