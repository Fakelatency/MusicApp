package com.example.musicapp.client;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.stage.StageStyle;

import java.io.IOException;
import java.util.Locale;
import java.util.ResourceBundle;

public class App extends Application {
    private double xOffset = 0;
    private double yOffset = 0;

    @Override
    public void start(Stage stage) throws IOException {
        // Load ResourceBundle (default Polish)
        ResourceBundle bundle = ResourceBundle.getBundle("com.example.musicapp.client.messages", new Locale("pl"));

        FXMLLoader fxmlLoader = new FXMLLoader(App.class.getResource("/main_view.fxml"), bundle);
        Scene scene = new Scene(fxmlLoader.load(), 1000, 800);

        // Load CSS
        scene.getStylesheets().add(getClass().getResource("/style.css").toExternalForm());

        // Transparent Stage
        scene.setFill(null);
        stage.initStyle(StageStyle.TRANSPARENT);
        stage.setScene(scene);
        stage.setTitle(bundle.getString("app.title"));

        // Dragging Logic
        scene.setOnMousePressed(event -> {
            xOffset = event.getSceneX();
            yOffset = event.getSceneY();
        });
        scene.setOnMouseDragged(event -> {
            stage.setX(event.getScreenX() - xOffset);
            stage.setY(event.getScreenY() - yOffset);
        });

        stage.show();
    }

    public static void main(String[] args) {
        launch();
    }
}
