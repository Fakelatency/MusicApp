package com.example.musicapp.server.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Data
@NoArgsConstructor
@Table(name = "songs")
public class Song {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String title;
    private String artist;
    private String filename;

    @Lob
    @Column(columnDefinition = "BLOB")
    private byte[] data;

    public Song(String title, String artist, String filename, byte[] data) {
        this.title = title;
        this.artist = artist;
        this.filename = filename;
        this.data = data;
    }
}

