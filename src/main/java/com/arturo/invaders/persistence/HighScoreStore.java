package com.arturo.invaders.persistence;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

/** Persiste solo el récord en un fichero {@code java.util.Properties} (clave {@code highscore}). */
public final class HighScoreStore {

    private static final String KEY = "highscore";

    private final Path path;

    public HighScoreStore(Path path) {
        this.path = path;
    }

    public static Path defaultPath() {
        return Path.of(System.getProperty("user.home"), ".space-invaders", "highscore.properties");
    }

    /** @return el récord guardado, o 0 si el fichero falta, no se puede leer o el valor no es válido */
    public int load() {
        Properties props = new Properties();
        try (InputStream in = Files.newInputStream(path)) {
            props.load(in);
            return Math.max(0, Integer.parseInt(props.getProperty(KEY, "0").trim()));
        } catch (IOException | RuntimeException e) {
            return 0;
        }
    }

    /** Guarda solo si supera el récord actual; @return true si se escribió. */
    public boolean save(int score) {
        if (score <= load()) {
            return false;
        }
        Properties props = new Properties();
        props.setProperty(KEY, Integer.toString(score));
        try {
            Files.createDirectories(path.getParent());
            try (OutputStream out = Files.newOutputStream(path)) {
                props.store(out, "Space Invaders");
            }
            return true;
        } catch (IOException e) {
            return false;
        }
    }
}
