package com.example.musicapp.server.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Data
@NoArgsConstructor
@Table(name = "play_history")
public class PlayHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long songId;
    private LocalDateTime playedAt;

    public PlayHistory(Long songId) {
        this.songId = songId;
        this.playedAt = LocalDateTime.now();
    }
}

