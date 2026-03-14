package com.example.musicapp.client.model;

import java.time.LocalTime;

public class Alarm {
    private LocalTime time;
    private Long songId;
    private String songTitle;
    private boolean enabled;

    public Alarm(LocalTime time, Long songId, String songTitle) {
        this.time = time;
        this.songId = songId;
        this.songTitle = songTitle;
        this.enabled = true;
    }

    public LocalTime getTime() {
        return time;
    }

    public Long getSongId() {
        return songId;
    }

    public String getSongTitle() {
        return songTitle;
    }

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    @Override
    public String toString() {
        return time + " - " + songTitle + (enabled ? " (On)" : " (Off)");
    }
}

