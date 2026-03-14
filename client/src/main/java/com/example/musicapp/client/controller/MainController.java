package com.example.musicapp.client.controller;

import com.example.musicapp.client.App;
import com.example.musicapp.client.model.Alarm;
import com.example.musicapp.client.model.ApiResponse;
import com.example.musicapp.client.service.ApiService;
import com.example.musicapp.client.service.MusicPlayerService;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Orientation;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.media.AudioEqualizer;
import javafx.scene.media.EqualizerBand;
import javafx.scene.shape.Rectangle;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.io.File;
import java.io.IOException;
import java.time.LocalTime;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.ResourceBundle;

public class MainController {

    @FXML
    private ListView<String> songListView;
    @FXML
    private ListView<String> historyListView;
    @FXML
    private Label nowPlayingLabel;

    // Player Controls
    @FXML
    private Slider volumeSlider;
    @FXML
    private Slider progressSlider;
    @FXML
    private Label currentTimeLabel;
    @FXML
    private Label totalTimeLabel;

    // Pomodoro
    @FXML
    private Label timerLabel;
    @FXML
    private Label timerModeLabel;

    // Alarm Picker
    @FXML
    private ListView<String> hourListView;
    @FXML
    private ListView<String> minuteListView;
    @FXML
    private Label alarmStatusLabel;

    // Alarm List & Add
    @FXML
    private ListView<Alarm> alarmListView;
    @FXML
    private ComboBox<String> alarmSongComboBox;

    // Settings
    @FXML
    private ComboBox<String> themeComboBox;
    @FXML
    private ComboBox<String> languageComboBox;
    @FXML
    private HBox equalizerContainer;
    @FXML
    private StackPane mainRoot;

    private final ApiService apiService = new ApiService();
    private final MusicPlayerService playerService = MusicPlayerService.getInstance();
    private List<Map<String, Object>> songs;

    // Pomodoro
    private Timeline pomodoroTimeline;
    private int timeSeconds = 25 * 60;
    private boolean isBreak = false;

    // Alarm
    private Timeline alarmTimeline;
    private ObservableList<Alarm> alarms = FXCollections.observableArrayList();

    // State Persistence (Static for simplicity across reloads)
    private static String currentTheme = "Dark";
    private static String currentLanguage = "Polski";

    @FXML
    public void initialize() {
        // Apply current theme immediately on root
        applyTheme(currentTheme);

        handleRefresh();

        // Alarm checker
        alarmTimeline = new Timeline(new KeyFrame(Duration.seconds(1), e -> checkAlarms()));
        alarmTimeline.setCycleCount(Timeline.INDEFINITE);
        alarmTimeline.play();

        // Initialize Picker
        initPicker();

        // Initialize Alarm List
        alarmListView.setItems(alarms);

        // Initialize Settings
        initSettings();

        // Bind Player Service
        bindPlayerService();
    }

    private void bindPlayerService() {
        // Bind Title
        nowPlayingLabel.textProperty().bind(playerService.currentTitleProperty());

        // Bind Volume
        volumeSlider.setValue(playerService.volumeProperty().get());
        playerService.volumeProperty().bind(volumeSlider.valueProperty());

        // Bind Progress
        playerService.currentTimeProperty().addListener((obs, old, current) -> {
            if (!progressSlider.isValueChanging()) {
                progressSlider.setValue(current.toSeconds());
            }
            currentTimeLabel.setText(formatTime(current));
        });

        playerService.totalTimeProperty().addListener((obs, old, total) -> {
            progressSlider.setMax(total.toSeconds());
            totalTimeLabel.setText(formatTime(total));
        });

        // Seek Logic
        progressSlider.valueProperty().addListener((obs, oldVal, newVal) -> {
            if (progressSlider.isValueChanging()) {
                playerService.seek(Duration.seconds(newVal.doubleValue()));
            }
        });
        progressSlider.setOnMouseClicked(e -> {
            playerService.seek(Duration.seconds(progressSlider.getValue()));
        });

        // Equalizer (Re-init if player exists)
        if (playerService.getMediaPlayer() != null) {
            initEqualizerUI(playerService.getMediaPlayer().getAudioEqualizer());
        }
    }

    private void initSettings() {
        // Add items first
        themeComboBox.getItems().clear();
        themeComboBox.getItems().addAll("Dark", "Light");

        languageComboBox.getItems().clear();
        languageComboBox.getItems().addAll("English", "Polski");

        // Set values without triggering events initially
        themeComboBox.setValue(currentTheme);
        languageComboBox.setValue(currentLanguage);

        // Add listeners AFTER setting initial values to avoid loops/double-firing
        themeComboBox.setOnAction(e -> {
            if (themeComboBox.getValue() != null && !themeComboBox.getValue().equals(currentTheme)) {
                applyTheme(themeComboBox.getValue());
            }
        });

        languageComboBox.setOnAction(e -> {
            if (languageComboBox.getValue() != null && !languageComboBox.getValue().equals(currentLanguage)) {
                applyLanguage(languageComboBox.getValue());
            }
        });
    }

    private void applyTheme(String theme) {
        currentTheme = theme;
        if (mainRoot != null) {
            mainRoot.getStyleClass().remove("light-theme");
            if ("Light".equals(theme)) {
                mainRoot.getStyleClass().add("light-theme");
            }
        }
    }

    private void applyLanguage(String lang) {
        currentLanguage = lang;
        Locale locale = "Polski".equals(lang) ? new Locale("pl") : Locale.ENGLISH;
        ResourceBundle bundle = ResourceBundle.getBundle("com.example.musicapp.client.messages", locale);

        try {
            Stage stage = (Stage) mainRoot.getScene().getWindow();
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
            stage.setTitle(bundle.getString("app.title"));

            // The new controller's initialize() will run and pick up static currentTheme
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void handleWidgetMode() {
        try {
            Stage stage = (Stage) themeComboBox.getScene().getWindow();
            FXMLLoader fxmlLoader = new FXMLLoader(App.class.getResource("/widget_view.fxml"));
            Scene scene = new Scene(fxmlLoader.load());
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
            stage.setWidth(300);
            stage.setHeight(150);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // Window Resize Logic
    private double xOffset = 0;
    private double yOffset = 0;

    @FXML
    private void handleWindowDragPressed(javafx.scene.input.MouseEvent event) {
        xOffset = event.getSceneX();
        yOffset = event.getSceneY();
    }

    @FXML
    private void handleWindowDragDragged(javafx.scene.input.MouseEvent event) {
        Stage stage = (Stage) ((javafx.scene.Node) event.getSource()).getScene().getWindow();
        stage.setX(event.getScreenX() - xOffset);
        stage.setY(event.getScreenY() - yOffset);
    }

    @FXML
    private void handleResizePressed(javafx.scene.input.MouseEvent event) {
        xOffset = event.getSceneX();
        yOffset = event.getSceneY();
    }

    @FXML
    private void handleResizeDragged(javafx.scene.input.MouseEvent event) {
        Stage stage = (Stage) ((javafx.scene.Node) event.getSource()).getScene().getWindow();

        // Simple resize: width = event.getSceneX(), height = event.getSceneY()
        // But getSceneX is relative to the scene (0,0 is top left).

        double newWidth = event.getSceneX();
        double newHeight = event.getSceneY();

        if (newWidth > 400)
            stage.setWidth(newWidth);
        if (newHeight > 300)
            stage.setHeight(newHeight);
    }

    @FXML
    private void handleOpenVisualizer() {
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(App.class.getResource("/visualizer_view.fxml"));
            Scene scene = new Scene(fxmlLoader.load());

            // Apply current theme
            scene.getStylesheets().add(App.class.getResource("/style.css").toExternalForm());
            if ("Light".equals(currentTheme)) {
                scene.getRoot().getStyleClass().add("light-theme");
            }

            // Transparent Scene
            scene.setFill(javafx.scene.paint.Color.TRANSPARENT);

            Stage stage = new Stage();
            stage.initStyle(javafx.stage.StageStyle.TRANSPARENT);
            stage.setTitle("Sound Visualization");
            stage.setScene(scene);
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void initPicker() {
        // Hours 00-23
        for (int i = 0; i < 24; i++) {
            hourListView.getItems().add(String.format("%02d", i));
        }
        // Minutes 00-59
        for (int i = 0; i < 60; i++) {
            minuteListView.getItems().add(String.format("%02d", i));
        }

        // Select current time or default
        hourListView.getSelectionModel().select(LocalTime.now().getHour());
        minuteListView.getSelectionModel().select(LocalTime.now().getMinute());

        // Scroll to selection
        hourListView.scrollTo(hourListView.getSelectionModel().getSelectedIndex());
        minuteListView.scrollTo(minuteListView.getSelectionModel().getSelectedIndex());
    }

    @FXML
    private void handleClose() {
        Platform.exit();
    }

    // --- Music Player ---

    @FXML
    private void handleUpload() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Audio Files", "*.mp3", "*.wav"));
        File file = fileChooser.showOpenDialog(null);
        if (file != null) {
            ApiResponse<String> response = apiService.uploadSong(file, file.getName(), "Unknown Artist");
            if (response.isSuccess()) {
                handleRefresh();
            } else {
                Alert alert = new Alert(Alert.AlertType.ERROR);
                alert.setTitle("Upload Error");
                alert.setHeaderText("Could not upload song");
                alert.setContentText(response.getMessage());
                alert.showAndWait();
            }
        }
    }

    @FXML
    private void handleRefresh() {
        songs = apiService.getSongs();
        songListView.getItems().clear();
        alarmSongComboBox.getItems().clear();

        if (songs != null && !songs.isEmpty()) {
            for (Map<String, Object> song : songs) {
                String songStr = song.get("title") + " - " + song.get("artist");
                songListView.getItems().add(songStr);
                alarmSongComboBox.getItems().add(songStr);
            }
        } else if (songs == null) {
            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setTitle("Connection Warning");
            alert.setHeaderText("Server unavailable");
            alert.setContentText("Could not retrieve song list. Please check if the server is running.");
            alert.showAndWait();
        }

        // Refresh History
        List<Map<String, Object>> history = apiService.getHistory();
        historyListView.getItems().clear();
        if (history != null) {
            for (Map<String, Object> song : history) {
                historyListView.getItems().add(song.get("title") + " - " + song.get("artist"));
            }
        }
    }

    @FXML
    private void handlePlay() {
        int index = songListView.getSelectionModel().getSelectedIndex();
        if (index >= 0 && index < songs.size()) {
            Map<String, Object> song = songs.get(index);
            Long id = ((Number) song.get("id")).longValue();
            String title = (String) song.get("title");

            String url = apiService.getStreamUrl(id);
            playerService.playSong(url, title);

            // Add to history
            apiService.addToHistory(id);
            handleRefresh(); // Refresh history list

            // Init Equalizer
            if (playerService.getMediaPlayer() != null) {
                initEqualizerUI(playerService.getMediaPlayer().getAudioEqualizer());
            }
        }
    }

    private void initEqualizerUI(AudioEqualizer equalizer) {
        equalizerContainer.getChildren().clear();
        if (equalizer == null)
            return;

        for (EqualizerBand band : equalizer.getBands()) {
            VBox bandBox = new VBox(5);
            bandBox.setAlignment(javafx.geometry.Pos.CENTER);

            Slider slider = new Slider(EqualizerBand.MIN_GAIN, EqualizerBand.MAX_GAIN, band.getGain());
            slider.setOrientation(Orientation.VERTICAL);
            slider.valueProperty().bindBidirectional(band.gainProperty());

            Label label = new Label(formatFreq(band.getCenterFrequency()));
            label.setStyle("-fx-font-size: 10px;");

            bandBox.getChildren().addAll(slider, label);
            equalizerContainer.getChildren().add(bandBox);
        }
    }

    private String formatFreq(double freq) {
        if (freq >= 1000) {
            return String.format("%.0fk", freq / 1000);
        }
        return String.format("%.0f", freq);
    }

    private String formatTime(Duration duration) {
        int minutes = (int) duration.toMinutes();
        int seconds = (int) duration.toSeconds() % 60;
        return String.format("%02d:%02d", minutes, seconds);
    }

    @FXML
    private void handlePause() {
        playerService.pause();
    }

    @FXML
    private void handleStop() {
        playerService.stop();
    }

    // --- Pomodoro ---

    @FXML
    private void handleStartTimer() {
        if (pomodoroTimeline != null) {
            pomodoroTimeline.stop();
        }
        pomodoroTimeline = new Timeline(new KeyFrame(Duration.seconds(1), e -> {
            timeSeconds--;
            updateTimerLabel();
            if (timeSeconds <= 0) {
                pomodoroTimeline.stop();
                Platform.runLater(() -> {
                    Alert alert = new Alert(Alert.AlertType.INFORMATION);
                    alert.setTitle("Pomodoro");
                    alert.setHeaderText(isBreak ? "Break over! Back to work." : "Work done! Take a break.");
                    alert.show();

                    // Auto switch mode? Let's just reset for now or switch manually
                    if (!isBreak) {
                        handleSetBreak();
                    } else {
                        handleSetWork();
                    }
                });
            }
        }));
        pomodoroTimeline.setCycleCount(Timeline.INDEFINITE);
        pomodoroTimeline.play();
    }

    @FXML
    private void handleStopTimer() {
        if (pomodoroTimeline != null) {
            pomodoroTimeline.stop();
        }
    }

    @FXML
    private void handleResetTimer() {
        if (pomodoroTimeline != null) {
            pomodoroTimeline.stop();
        }
        if (isBreak) {
            timeSeconds = 5 * 60;
        } else {
            timeSeconds = 25 * 60;
        }
        updateTimerLabel();
    }

    @FXML
    private void handleIncreaseTime() {
        timeSeconds += 5 * 60;
        updateTimerLabel();
    }

    @FXML
    private void handleDecreaseTime() {
        timeSeconds = Math.max(0, timeSeconds - 5 * 60);
        updateTimerLabel();
    }

    @FXML
    private void handleSetWork() {
        isBreak = false;
        timerModeLabel.setText("Work Time");
        timeSeconds = 25 * 60;
        updateTimerLabel();
        if (pomodoroTimeline != null)
            pomodoroTimeline.stop();
    }

    @FXML
    private void handleSetBreak() {
        isBreak = true;
        timerModeLabel.setText("Break Time");
        timeSeconds = 5 * 60;
        updateTimerLabel();
        if (pomodoroTimeline != null)
            pomodoroTimeline.stop();
    }

    private void updateTimerLabel() {
        int minutes = timeSeconds / 60;
        int seconds = timeSeconds % 60;
        timerLabel.setText(String.format("%02d:%02d", minutes, seconds));
    }

    // --- Alarm ---

    @FXML
    private void handleAddAlarm() {
        try {
            String hourStr = hourListView.getSelectionModel().getSelectedItem();
            String minuteStr = minuteListView.getSelectionModel().getSelectedItem();
            int songIndex = alarmSongComboBox.getSelectionModel().getSelectedIndex();

            if (hourStr != null && minuteStr != null && songIndex >= 0) {
                LocalTime time = LocalTime.of(Integer.parseInt(hourStr), Integer.parseInt(minuteStr));
                Map<String, Object> song = songs.get(songIndex);
                Long songId = ((Number) song.get("id")).longValue();
                String songTitle = (String) song.get("title");

                alarms.add(new Alarm(time, songId, songTitle));
                alarmStatusLabel.setText("Alarm added!");
            } else {
                alarmStatusLabel.setText("Select time and song");
            }
        } catch (Exception e) {
            alarmStatusLabel.setText("Error adding alarm");
        }
    }

    @FXML
    private void handleDeleteAlarm() {
        Alarm selected = alarmListView.getSelectionModel().getSelectedItem();
        if (selected != null) {
            alarms.remove(selected);
        }
    }

    private void checkAlarms() {
        LocalTime now = LocalTime.now();
        if (now.getSecond() == 0) {
            for (Alarm alarm : alarms) {
                if (alarm.isEnabled() &&
                        alarm.getTime().getHour() == now.getHour() &&
                        alarm.getTime().getMinute() == now.getMinute()) {

                    Platform.runLater(() -> {
                        String url = apiService.getStreamUrl(alarm.getSongId());
                        playerService.playSong(url, "ALARM: " + alarm.getSongTitle());

                        Alert alert = new Alert(Alert.AlertType.INFORMATION);
                        alert.setTitle("Alarm");
                        alert.setHeaderText("Wake up! " + alarm.getSongTitle());
                        alert.show();
                    });
                }
            }
        }
    }
}
