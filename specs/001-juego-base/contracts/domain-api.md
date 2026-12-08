# Contrato: API del dominio consumida por `ui`/`audio`/`persistence`

```java
public final class Game {
    public Game(GameConfig cfg, RandomSource rnd, int highScore);
    public void update(double dt, InputState in);   // dt = 1/60 fijo
    public GameState state();
    public int score(); public int highScore(); public int wave();
    public Player player();                          // solo lectura
    public Formation formation();
    public List<Bullet> playerBullets(), enemyBullets();
    public List<Explosion> explosions();
    public List<GameEvent> drainEvents();            // eventos del último update
}
public interface RandomSource { double nextDouble(); int nextInt(int bound); }
public record InputState(int moveDir, double targetX /*NaN = sin ratón*/, boolean fire,
                         boolean pausePressed, boolean startPressed) {}
```

Reglas de contrato:
- `ui` solo llama a `update` y a los getters; nunca muta el estado.
- `update` es determinista: misma semilla + misma secuencia de `InputState` ⇒ mismo estado (SC-005).
- En `PAUSED` y `MENU`, `update` no avanza ningún temporizador.
- `GameEvent` → sonido: `ShotFired`→disparo, `AlienKilled`→explosión, `PlayerHit`→pérdida de vida.
- Controles: ←/→ o A/D, ratón (X), espacio/clic = disparo, P/Esc = pausa, M = silencio, Enter = jugar.
- Textos de UI en español: "Jugar", "Pausa", "Fin de partida", "Puntos", "Vidas", "Récord".
