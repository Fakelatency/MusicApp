package com.example.musicapp.client.controller;

import com.example.musicapp.client.App;
import com.example.musicapp.client.service.MusicPlayerService;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.shape.Rectangle;
import javafx.stage.Stage;
import javafx.stage.StageStyle;

import java.io.IOException;
import java.util.Locale;
import java.util.ResourceBundle;

public class WidgetController {

    @FXML
    private Label songTitleLabel;
    @FXML
    private Button playPauseButton;
    @FXML
    private HBox visualizerContainer;

    private final MusicPlayerService playerService = MusicPlayerService.getInstance();
    private static final int BANDS = 15;
    private Rectangle[] bars;

    @FXML
    public void initialize() {
        // Bind Title
        songTitleLabel.textProperty().bind(playerService.currentTitleProperty());

        // Bind Play/Pause Button
        playerService.isPlayingProperty().addListener((obs, old, isPlaying) -> {
            playPauseButton.setText(isPlaying ? "⏸" : "▶");
        });
        playPauseButton.setText(playerService.isPlayingProperty().get() ? "⏸" : "▶");

        // Init Visualizer
        initVisualizer();

        // Bind Visualizer
        playerService.setSpectrumListener((timestamp, duration, magnitudes, phases) -> {
            for (int i = 0; i < BANDS && i < magnitudes.length; i++) {
                double mag = magnitudes[i];
                double height = 60 + mag;
                height = Math.max(2, height * 1.2);
                height = Math.min(40, height); // Clamp to visualizerContainer's prefHeight
                bars[i].setHeight(height);
            }
        });
    }

    private void initVisualizer() {
        bars = new Rectangle[BANDS];
        for (int i = 0; i < BANDS; i++) {
            Rectangle bar = new Rectangle(8, 2);
            bar.setStyle("-fx-fill: white; -fx-opacity: 0.8;");
            bars[i] = bar;
            visualizerContainer.getChildren().add(bar);
        }
    }

    @FXML
    private void handlePlayPause() {
        if (playerService.isPlayingProperty().get()) {
            playerService.pause();
        } else {
            playerService.resume();
        }
    }

    @FXML
    private void handleExpand() {
        try {
            Stage stage = (Stage) songTitleLabel.getScene().getWindow();

            // Reload Main View

            ResourceBundle bundle = ResourceBundle.getBundle("com.example.musicapp.client.messages", Locale.ENGLISH); // Default
                                                                                                                      // or
                                                                                                                      // saved
            FXMLLoader fxmlLoader = new FXMLLoader(App.class.getResource("/main_view.fxml"), bundle);
            Scene scene = new Scene(fxmlLoader.load(), 800, 600);
            scene.getStylesheets().add(App.class.getResource("/style.css").toExternalForm());
            scene.setFill(null);

            // Dragging Logic
            final double[] xOffset = { 0 };
            final double[] yOffset = { 0 };
            scene.setOnMousePressed(event -> {
                xOffset[0] = event.getSceneX();
                yOffset[0] = event.getSceneY();
            });
            scene.setOnMouseDragged(event -> {
                stage.setX(event.getScreenX() - xOffset[0]);
                stage.setY(event.getScreenY() - yOffset[0]);
            });

            stage.setScene(scene);
            stage.setWidth(800);
            stage.setHeight(600);
            stage.centerOnScreen();

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void handleClose() {
        Platform.exit();
    }
}
