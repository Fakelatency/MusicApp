module com.example.musicapp.client {
    requires javafx.controls;
    requires javafx.fxml;
    requires javafx.media;
    requires com.fasterxml.jackson.databind;
    requires java.net.http;

    opens com.example.musicapp.client to javafx.fxml;
    opens com.example.musicapp.client.model to com.fasterxml.jackson.databind, javafx.fxml;
    exports com.example.musicapp.client;
    exports com.example.musicapp.client.controller;
    exports com.example.musicapp.client.model;
    opens com.example.musicapp.client.controller to javafx.fxml;
}

