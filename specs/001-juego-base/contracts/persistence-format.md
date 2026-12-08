# Contrato: persistencia del récord

- Ruta: `${user.home}/.space-invaders/highscore.properties`
- Formato `java.util.Properties`: `highscore=<entero ≥ 0>`
- `HighScoreStore.load()`: archivo ausente, ilegible o valor no numérico/negativo ⇒ `0`, sin excepción.
- `HighScoreStore.save(int)`: crea el directorio si falta; solo se guarda si supera el récord actual.
- Constructor con `Path` inyectable para pruebas (`@TempDir`).
