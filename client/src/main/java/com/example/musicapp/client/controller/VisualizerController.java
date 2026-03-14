package com.example.musicapp.client.controller;

import com.example.musicapp.client.service.MusicPlayerService;
import javafx.animation.AnimationTimer;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
import javafx.scene.shape.Rectangle;
import javafx.stage.Stage;

import java.util.Map;

public class VisualizerController {

    @FXML
    private HBox visualizerContainer;
    @FXML
    private Label codecLabel;
    @FXML
    private Label sampleRateLabel;
    @FXML
    private Label channelsLabel;

    private final MusicPlayerService playerService = MusicPlayerService.getInstance();
    private static final int BANDS = 64;
    private Rectangle[] bars;
    private Rectangle[] peakLines;
    private double[] peaks;
    private float[] smoothMagnitudes = new float[BANDS];
    private long lastUpdate = 0;

    // Window Dragging
    private double xOffset = 0;
    private double yOffset = 0;

    @FXML
    public void initialize() {
        initVisualizer();
        updateMetadata(); // Initial check

        // Initialize peaks array
        peaks = new double[BANDS];

        // Bind Visualizer
        playerService.setSpectrumListener((timestamp, duration, magnitudes, phases) -> {
            for (int i = 0; i < BANDS && i < magnitudes.length; i++) {
                // Smoothing
                float mag = magnitudes[i];
                smoothMagnitudes[i] = smoothMagnitudes[i] * 0.6f + mag * 0.4f; // Faster response

                // Dynamic Height Calculation
                double containerHeight = visualizerContainer.getHeight();
                if (containerHeight <= 0)
                    containerHeight = 350; // Fallback

                double height = 60 + smoothMagnitudes[i];
                height = Math.max(2, height * 5);
                height = Math.min(containerHeight, height); // Cap at container height

                // Update Bar
                bars[i].setHeight(height);

                // Peak Logic
                if (height > peaks[i]) {
                    peaks[i] = height;
                    // Update line immediately
                    double peakY = containerHeight - peaks[i] - 3;
                    peakLines[i].setLayoutY(peakY);
                }
            }
        });

        // Animation Timer for falling peaks (independent of spectrum updates)
        new AnimationTimer() {
            @Override
            public void handle(long now) {
                if (lastUpdate > 0) {
                    double elapsed = (now - lastUpdate) / 1_000_000_000.0;

                    // Dynamic container height
                    double containerHeight = visualizerContainer.getHeight();
                    if (containerHeight <= 0)
                        containerHeight = 350;

                    double decay = 175 * elapsed;

                    for (int i = 0; i < BANDS; i++) {
                        peaks[i] = Math.max(bars[i].getHeight(), peaks[i] - decay);

                        double peakY = containerHeight - peaks[i] - 3;
                        peakLines[i].setLayoutY(peakY);
                    }
                }
                lastUpdate = now;
            }
        }.start();

        // Metadata listener
        playerService.currentTitleProperty().addListener((obs, old, val) -> updateMetadata());
    }

    private void initVisualizer() {
        visualizerContainer.getChildren().clear();
        bars = new Rectangle[BANDS];
        peakLines = new Rectangle[BANDS];

        for (int i = 0; i < BANDS; i++) {
            Pane bandPane = new Pane();
            // Allow pane to grow vertically
            bandPane.setPrefWidth(10);
            bandPane.setMaxHeight(Double.MAX_VALUE);

            bandPane.prefHeightProperty().bind(visualizerContainer.heightProperty());

            // Bar
            Rectangle bar = new Rectangle(8, 2);
            bar.setStyle("-fx-fill: -fx-primary-color;");
            bar.setArcWidth(8); // Roundness
            bar.setArcHeight(8);

            // Align bar to bottom of Pane
            bar.setLayoutX(1);
            bar.yProperty().bind(bandPane.heightProperty().subtract(bar.heightProperty()));

            // Peak Line
            Rectangle peak = new Rectangle(8, 2);
            peak.setStyle("-fx-fill: red;");
            peak.setArcWidth(2);
            peak.setArcHeight(2);
            peak.setLayoutX(1);
            // Y is set manually in loop

            bandPane.getChildren().addAll(bar, peak);
            visualizerContainer.getChildren().add(bandPane);

            bars[i] = bar;
            peakLines[i] = peak;
        }
    }

    @FXML
    private void handleClose() {
        Stage stage = (Stage) visualizerContainer.getScene().getWindow();
        stage.close();
    }

    @FXML
    private void handleWindowDragPressed(MouseEvent event) {
        xOffset = event.getSceneX();
        yOffset = event.getSceneY();
    }

    @FXML
    private void handleWindowDragDragged(MouseEvent event) {
        Stage stage = (Stage) visualizerContainer.getScene().getWindow();
        stage.setX(event.getScreenX() - xOffset);
        stage.setY(event.getScreenY() - yOffset);
    }

    private void updateMetadata() {
        MediaPlayer mp = playerService.getMediaPlayer();
        if (mp != null && mp.getMedia() != null) {
            Media media = mp.getMedia();
            Map<String, Object> metadata = media.getMetadata();

            String source = media.getSource();
            String format = "Unknown";
            if (source.endsWith(".mp3"))
                format = "MP3";
            else if (source.endsWith(".wav"))
                format = "WAV";

            codecLabel.setText("Format: " + format);
            channelsLabel.setText("Channels: Stereo");
            sampleRateLabel.setText("Rate: 44.1 kHz");
        }
    }
}
