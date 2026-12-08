package com.arturo.invaders.ui;

import javafx.scene.image.Image;

import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;

/** Carga y cachea los sprites de {@code /assets/sprites/<nombre>.png}. */
public final class SpriteAtlas {

    private final Map<String, Image> cache = new HashMap<>();

    public Image get(String name) {
        return cache.computeIfAbsent(name, SpriteAtlas::load);
    }

    private static Image load(String name) {
        String path = "/assets/sprites/" + name + ".png";
        try (InputStream in = SpriteAtlas.class.getResourceAsStream(path)) {
            if (in == null) {
                throw new IllegalStateException("Sprite no encontrado: " + path);
            }
            return new Image(in);
        } catch (IOException e) {
            throw new IllegalStateException("No se pudo leer el sprite: " + path, e);
        }
    }
}
