# Project File Tree & Descriptions

This document provides an overview of the project's file structure and the purpose of each key component.


JavaMusicApp/
├── server/                        # Backend: Spring Boot Application
│   ├── src/main/java/com/example/musicapp/server/
│   │   ├── model/
│   │   │   ├── Song.java          # JPA entity for music files and metadata
│   │   │   ├── PlayHistory.java   # JPA entity for tracking playback history
│   │   │   └── ApiResponse.java   # [Generic] Shared response wrapper for API
│   │   ├── controller/
│   │   │   └── SongController.java # REST endpoints (Upload, Stream, Stats, History)
│   │   ├── repository/
│   │   │   ├── SongRepository.java # JPA interface for Song data access
│   │   │   └── PlayHistoryRepository.java # JPA interface for PlayHistory data
│   │   └── ServerApplication.java # Entry point for the Spring Boot server
│   └── pom.xml                    # Server-side Maven dependencies
│
├── client/                        # Frontend: JavaFX Application
│   ├── src/main/java/com/example/musicapp/client/
│   │   ├── model/
│   │   │   ├── Alarm.java          # Simple model for scheduled alarms
│   │   │   └── ApiResponse.java    # [Generic] Matches server-side generic wrapper
│   │   ├── controller/
│   │   │   ├── MainController.java # Main UI logic (Player, Pomodoro, Alarms)
│   │   │   ├── VisualizerController.java # Logic for audio spectrum rendering
│   │   │   └── WidgetController.java   # Small-scale player widget logic
│   │   ├── service/
│   │   │   ├── ApiService.java     # HTTP Client for server communication
│   │   │   └── MusicPlayerService.java # Singleton bridge for UI and Media Player
│   │   └── App.java                # Entry point for the JavaFX client
│   ├── src/main/resources/
│   │   ├── main_view.fxml          # XML layout for the main window
│   │   ├── visualizer_view.fxml    # XML layout for the sound visualizer
│   │   ├── widget_view.fxml        # XML layout for the compact widget
│   │   └── style.css               # Vanilla CSS for styling (Dark/Light themes)
│   └── pom.xml                     # Client-side Maven dependencies
│
├── README.md                      # General project overview
├── TUTORIAL.md                    # Startup and usage guide
├── TECHNICAL_SUMMARY.md           # Architecture and grading documentation
└── FILE_TREE.md                   # This file (Structure map)
```

##  Key Directory Descriptions

- **`server/`**: Handles the heavy lifting. Stores music tracks in a database, provides a streaming API, and manages playback history. It uses Spring Boot, JPA, and H2.
- **`client/`**: The visual portion of the app. Built with JavaFX, it provides a feature-rich UI with multiple views (Main, Widget, Visualizer).
- **`src/main/resources/` (Client)**: Contains all the "skinning" of the app. FXML defines the structure, and CSS defines the look.
- **`src/main/java/**/model/`**: Contains the data objects used throughout the system.
- **`src/main/java/**/controller/`**: Contains the brains of the application—handling user clicks on the client and API requests on the server.
