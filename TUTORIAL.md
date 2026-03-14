# Tutorial: How to Start and Use JavaMusicApp

Follow these steps to get the application up and running on your local machine.

##  Prerequisites

- **Java Development Kit (JDK) 17**: Ensure you have JDK 17 installed and your `JAVA_HOME` environment variable is set.
- **Apache Maven**: Make sure Maven is installed and available in your `PATH`.
- **Internet Connection**: Required for the first run to download dependencies.

---

##  Step 1: Start the Server

The server handles song storage, streaming, and metadata.

1.  Open a terminal (Command Prompt or PowerShell) and navigate to the project root.
2.  Go to the `server` directory:
    ```powershell
    cd server
    ```
3.  Run the Spring Boot application:
    ```powershell
    mvn spring-boot:run
    ```
4.  Wait for the log to show: `Started ServerApplication in ... seconds`.
    *The server is now running on `http://localhost:8080`.*

---

##  Step 2: Start the Client

The client is the graphical interface where you interact with the music.

1.  Open a **new** terminal window and navigate to the project root.
2.  Go to the `client` directory:
    ```powershell
    cd client
    ```
3.  Run the JavaFX application:
    ```powershell
    mvn javafx:run
    ```
4.  The main application window should appear.

---

## 🎹 How to Use the App

### 1. Adding Music
- Click the **Upload** button (or similar icon).
- Select an `.mp3` or `.wav` file from your computer.
- Click **Refresh** to see the new song in your list.

### 2. Playing Music
- Select a song from the list.
- Click **Play**.
- Use the **Volume** and **Progress** sliders to control the audio.
- Toggle the **Equalizer** bands to adjust the frequency response.

### 3. Using Pomodoro
- Go to the **Pomodoro** tab.
- Click **Start** to begin a 25-minute work session.
- The app will alert you when it's time for a break.

### 4. Setting Alarms
- Go to the **Alarm** tab.
- Select a time (Hour/Minute).
- Choose a song from the dropdown menu.
- Click **Add Alarm**.
- Ensure the app stays open; it will play the song at the specified time.

### 5. Customization
- Use the **Settings** section to switch between **Dark** and **Light** themes.
- Change the language to **Polski** if preferred.

---

## ⚠️ Troubleshooting

- **Port 8080 occupied**: If the server fails to start, ensure no other application (like Tomcat or another Spring app) is using port 8080.
- **Maven Errors**: If you get dependency errors, try running `mvn clean install` in both `server` and `client` directories.
- **No Sound**: Ensure your system volume is up and the correct output device is selected in your OS settings.
