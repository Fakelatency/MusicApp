package com.example.musicapp.client.service;

import javafx.beans.property.*;
import javafx.scene.media.AudioSpectrumListener;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
import javafx.util.Duration;

public class MusicPlayerService {
    private static MusicPlayerService instance;
    private MediaPlayer mediaPlayer;

    // Properties for UI binding
    private final StringProperty currentTitle = new SimpleStringProperty("Not Playing");
    private final DoubleProperty volume = new SimpleDoubleProperty(0.5);
    private final ObjectProperty<Duration> currentTime = new SimpleObjectProperty<>(Duration.ZERO);
    private final ObjectProperty<Duration> totalTime = new SimpleObjectProperty<>(Duration.ZERO);
    private final BooleanProperty isPlaying = new SimpleBooleanProperty(false);

    // Spectrum Data
    private float[] magnitudes = new float[128];
    private float[] phases = new float[128];
    private AudioSpectrumListener spectrumListener;

    private MusicPlayerService() {
    }

    public static MusicPlayerService getInstance() {
        if (instance == null) {
            instance = new MusicPlayerService();
        }
        return instance;
    }

    public void playSong(String url, String title) {
        if (mediaPlayer != null) {
            mediaPlayer.stop();
            mediaPlayer.dispose();
        }

        Media media = new Media(url);
        mediaPlayer = new MediaPlayer(media);
        mediaPlayer.volumeProperty().bind(volume);

        // Time Listener
        mediaPlayer.currentTimeProperty().addListener((obs, old, newVal) -> {
            currentTime.set(newVal);
        });

        mediaPlayer.setOnReady(() -> {
            totalTime.set(media.getDuration());
            mediaPlayer.play();
            isPlaying.set(true);
            // Lower latency for smoother visualizer (default is 0.1)
            mediaPlayer.setAudioSpectrumInterval(0.02);
        });

        mediaPlayer.setOnEndOfMedia(() -> {
            isPlaying.set(false);
            // Auto-play next logic could go here
        });

        // Spectrum Listener Proxy
        mediaPlayer.setAudioSpectrumListener((timestamp, duration, mags, phs) -> {
            System.arraycopy(mags, 0, magnitudes, 0, mags.length);
            System.arraycopy(phs, 0, phases, 0, phs.length);
            if (spectrumListener != null) {
                spectrumListener.spectrumDataUpdate(timestamp, duration, mags, phs);
            }
        });

        currentTitle.set(title);
    }

    public void resume() {
        if (mediaPlayer != null) {
            mediaPlayer.play();
            isPlaying.set(true);
        }
    }

    public void pause() {
        if (mediaPlayer != null) {
            mediaPlayer.pause();
            isPlaying.set(false);
        }
    }

    public void stop() {
        if (mediaPlayer != null) {
            mediaPlayer.stop();
            isPlaying.set(false);
            currentTitle.set("Stopped");
        }
    }

    public void seek(Duration time) {
        if (mediaPlayer != null) {
            mediaPlayer.seek(time);
        }
    }

    public void setSpectrumListener(AudioSpectrumListener listener) {
        this.spectrumListener = listener;
    }

    public MediaPlayer getMediaPlayer() {
        return mediaPlayer;
    }

    // Property Getters
    public StringProperty currentTitleProperty() {
        return currentTitle;
    }

    public DoubleProperty volumeProperty() {
        return volume;
    }

    public ObjectProperty<Duration> currentTimeProperty() {
        return currentTime;
    }

    public ObjectProperty<Duration> totalTimeProperty() {
        return totalTime;
    }

    public BooleanProperty isPlayingProperty() {
        return isPlaying;
    }
}

