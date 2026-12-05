package org.example.bioquest.util;

import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
import javafx.util.Duration;

import java.net.URL;

/**
 * Gestiona la música ambiental de BioQuest con transiciones suaves y control global de silencio.
 */
public final class AudioManager {

    private static final String MUSIC_BASE = "/org/example/bioquest/musica/";
    private static final double DEFAULT_VOLUME = 0.42;

    private static final AudioManager INSTANCE = new AudioManager();

    private final BooleanProperty muted = new SimpleBooleanProperty(false);
    private MediaPlayer currentPlayer;
    private String currentTrack;

    private AudioManager() {
        muted.addListener((obs, oldVal, newVal) -> {
            if (currentPlayer != null) {
                currentPlayer.setMute(newVal);
            }
        });
    }

    public static AudioManager getInstance() {
        return INSTANCE;
    }

    public BooleanProperty mutedProperty() {
        return muted;
    }

    public boolean isMuted() {
        return muted.get();
    }

    public void toggleMute() {
        muted.set(!muted.get());
    }

    /**
     * Reproduce una pista de música en bucle con entrada suave (fade-in).
     * Si ya está sonando la misma pista, no la reinicia.
     */
    public void playMusic(String filename) {
        if (filename == null || filename.equals(currentTrack)) {
            return;
        }
        stopCurrent();
        currentTrack = filename;

        try {
            URL url = AudioManager.class.getResource(MUSIC_BASE + filename);
            if (url == null) {
                System.err.println("Pista de audio no encontrada: " + MUSIC_BASE + filename);
                return;
            }
            Media media = new Media(url.toExternalForm());
            MediaPlayer player = new MediaPlayer(media);
            player.setCycleCount(MediaPlayer.INDEFINITE);
            player.setMute(muted.get());
            player.setVolume(0.0);
            player.setOnError(() -> System.err.println("Error de reproducción de audio: " + player.getError()));
            player.setOnReady(() -> {
                player.play();
                Timeline fadeIn = new Timeline(
                        new KeyFrame(Duration.ZERO, new KeyValue(player.volumeProperty(), 0.0)),
                        new KeyFrame(Duration.millis(900), new KeyValue(player.volumeProperty(), DEFAULT_VOLUME))
                );
                fadeIn.play();
            });
            currentPlayer = player;
        } catch (Exception e) {
            System.err.println("Audio no disponible en este entorno: " + e.getMessage());
        }
    }

    public void playTitleMusic() {
        playMusic("mainmusic.mp4");
    }

    public void playLevelMusic(int nivel) {
        String track = switch (nivel) {
            case 1 -> "amazon.mp4";
            case 2 -> "highlandsundance.mp4";
            case 3 -> "acordeondelcaribe.mp4";
            case 4 -> "acrossthellanos.mp4";
            default -> "amazon.mp4";
        };
        playMusic(track);
    }

    public void stopAll() {
        stopCurrent();
        currentTrack = null;
    }

    private void stopCurrent() {
        if (currentPlayer != null) {
            MediaPlayer old = currentPlayer;
            currentPlayer = null;
            try {
                old.stop();
                old.dispose();
            } catch (Exception ignored) {
            }
        }
    }
}
