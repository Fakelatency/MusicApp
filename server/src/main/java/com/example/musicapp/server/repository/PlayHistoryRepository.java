package com.example.musicapp.server.repository;

import com.example.musicapp.server.model.PlayHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PlayHistoryRepository extends JpaRepository<PlayHistory, Long> {
    List<PlayHistory> findTop10ByOrderByPlayedAtDesc();
}

