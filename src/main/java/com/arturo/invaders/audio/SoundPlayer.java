package com.arturo.invaders.audio;

import com.arturo.invaders.domain.GameEvent;
import javafx.scene.media.AudioClip;

import java.net.URL;

/** Efectos cortos precargados; sin música. */
public final class SoundPlayer {

    private final AudioClip shoot = load("shoot");
    private final AudioClip explosion = load("explosion");
    private final AudioClip lifeLost = load("life-lost");
    private boolean muted;

    public void play(GameEvent event) {
        if (muted) {
            return;
        }
        switch (event) {
            case GameEvent.ShotFired e -> shoot.play();
            case GameEvent.AlienHit e -> explosion.play();
            case GameEvent.PlayerHit e -> lifeLost.play();
            case GameEvent.WaveCleared e -> { }
            case GameEvent.GameOver e -> { }
        }
    }

    public void toggleMute() {
        muted = !muted;
    }

    public boolean muted() {
        return muted;
    }

    private static AudioClip load(String name) {
        String path = "/assets/sounds/" + name + ".wav";
        URL url = SoundPlayer.class.getResource(path);
        if (url == null) {
            throw new IllegalStateException("Sonido no encontrado: " + path);
        }
        return new AudioClip(url.toExternalForm());
    }
}
