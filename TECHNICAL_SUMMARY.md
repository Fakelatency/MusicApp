# Technical Summary: JavaMusicApp Architecture

This document providing a detailed technical overview of the JavaMusicApp, explaining "how it works under the hood" to assist in academic presentations.

##  General Architecture

The project follows a **Client-Server Architecture** using a **RESTful API** for communication.

-   **Backend (Server)**: A Spring Boot application that acts as the source of truth for music data and files.
-   **Frontend (Client)**: A JavaFX desktop application that provides the user interface and handles audio playback.

---

##  Backend Deep Dive (Spring Boot)

### 1. Data Persistence
-   **Database**: Uses **H2**, an in-memory database (can be configured for file-based persistence).
-   **ORM**: **Spring Data JPA** (Hibernate) is used to map Java objects (`Song`, `PlayHistory`) to database tables.
-   **Models**:
    -   `Song`: Stores metadata (title, artist) and the actual audio file as a `BLOB` (Binary Large Object).
    -   `PlayHistory`: Stores references to played songs and timestamps.

### 2. REST Controller (`SongController`)
-   **Upload**: Uses `MultipartFile` to receive files from the client.
-   **Streaming**: The `/api/songs/{id}/stream` endpoint returns a `ByteArrayResource`. This allows the client to stream the music without downloading the entire file first.
-   **DTOs**: Uses Data Transfer Objects (`SongDTO`) to send metadata without sending the heavy byte array of the music file until it's actually needed for playback.

---

##  Frontend Deep Dive (JavaFX)

### 1. UI Pattern (MVC)
The client follows the **Model-View-Controller** pattern:
-   **View**: Defined in `.fxml` files (XML-based layout).
-   **Controller**: Java classes (like `MainController`) that handle logic and user events.
-   **Model**: Simple POJOs for `Alarm` and data maps for songs.

### 2. Audio Processing
-   **MediaPlayer**: The core JavaFX component used for playback.
-   **Equalizer**: Utilizes the `AudioEqualizer` class provided by JavaFX. It consists of multiple `EqualizerBand` objects, each controlling a specific frequency range.
-   **Visualization**: The `VisualizerController` uses a `Timeline` to periodically sample the audio spectrum from the `MediaPlayer` and update the UI rectangles.

### 3. Productivity Features
-   **Pomodoro Timer**: Implemented using a JavaFX `Timeline`. It decrements a counter every second and triggers UI updates. When it reaches zero, it swaps between "Work" and "Break" states.
-   **Alarm System**: A background `Timeline` checks every second if the current `LocalTime` matches any scheduled `Alarm`. If a match is found, it triggers the `playerService` to play the selected song.

### 4. Networking (`ApiService`)
-   Uses the native **Java HTTP Client** (introduced in Java 11).
-   Handles asynchronous communication to prevent the UI from "freezing" during network calls.

##  Grading Requirements Alignment (Grade 5 Ready)

This project has been refined to meet all requirements for a **Grade 5 (Ocena 5)** according to the "Aplikacja desktopowa" and "Aplikacja wykorzystująca Spring'a" rubrics.

###  Grade 3 & 4 Requirements (Foundations)
-   **Client-Server Architecture**: JavaFX client communicating with a Spring Boot server via REST.
-   **Database with Raw SQL**: A specific `/api/songs/stats` endpoint in `SongController` uses **JdbcTemplate** to execute raw SQL (`SELECT COUNT(*)...`), satisfying the requirement for direct database interaction without mapping.
-   **Database with Server**: The server manages an H2 database to store music files and history.

###  Grade 5 Requirements (Advanced)
-   **Streams & Lambda Expressions**: Extensive use throughout the project.
    -   *Example*: `SongController.java` uses streams to filter search results and map database entities to DTOs.
    -   *Example*: `MainController.java` uses lambdas for UI event handling and background Timelines.
-   **Custom Generic Types**: 
    -   Implemented a custom generic wrapper class **`ApiResponse<T>`** on both the server and client. This class handles all communication payloads, demonstrating mastery of Java Generics.
-   **JPA (Java Persistence API)**: Used Spring Data JPA for the primary data management of songs and history, fulfilling the "użycie JPA do obsługi bazy danych" requirement.
-   **Modern Networking**: Uses the Java 11+ `HttpClient` for non-blocking communication.

---

##  Key Components & Logic

-   **Streaming**: The server returns a `ByteArrayResource` with the `APPLICATION_OCTET_STREAM` content type, allowing the JavaFX `MediaPlayer` to treat the URL as a live stream.
-   **Generic Persistence**: `ApiResponse<T>` allows for a uniform response structure, making it easier to handle errors and success messages across the entire client application.
-   **Audio Spectrum**: The `VisualizerController` leverages the `AudioSpectrumListener` to get real-time audio data, which is then mapped to UI elements using modern Java collection streams.

---

