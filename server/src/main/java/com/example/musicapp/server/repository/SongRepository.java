package com.example.musicapp.server.repository;

import com.example.musicapp.server.model.Song;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SongRepository extends JpaRepository<Song, Long> {
    boolean existsByTitleAndArtist(String title, String artist);
}

