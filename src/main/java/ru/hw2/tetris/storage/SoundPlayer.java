package ru.hw2.tetris.storage;

import java.net.URL;
import javafx.scene.media.AudioClip;

/** Воспроизведение звука окончания игры. Ресурс загружается из classpath, без абсолютных путей. */
public final class SoundPlayer {
    private static final String RESOURCE = "/sounds/gameover.wav";

    private AudioClip clip;
    private String loadError;

    public SoundPlayer() {
        try {
            URL url = SoundPlayer.class.getResource(RESOURCE);
            if (url == null) {
                loadError = "ресурс " + RESOURCE + " не найден";
            } else {
                clip = new AudioClip(url.toExternalForm());
            }
        } catch (Exception | LinkageError e) {
            loadError = e.getMessage() == null ? e.getClass().getSimpleName() : e.getMessage();
        }
    }

    /** @return true, если звук запущен; false — звук недоступен (см. {@link #error()}). */
    public boolean play() {
        if (clip == null) {
            return false;
        }
        try {
            clip.play();
            return true;
        } catch (Exception e) {
            loadError = e.getMessage() == null ? e.getClass().getSimpleName() : e.getMessage();
            return false;
        }
    }

    public String error() {
        return loadError;
    }
}
