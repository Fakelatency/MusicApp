package com.example.musicapp.server.controller;

import com.example.musicapp.server.model.ApiResponse;
import com.example.musicapp.server.model.Song;
import com.example.musicapp.server.repository.SongRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/songs")
@CrossOrigin(origins = "*")
public class SongController {

    @Autowired
    private SongRepository songRepository;

    @Autowired
    private JdbcTemplate jdbcTemplate; // For Raw SQL requirements

    @PostMapping("/upload")
    public ApiResponse<String> uploadSong(@RequestParam("file") MultipartFile file,
            @RequestParam("title") String title,
            @RequestParam("artist") String artist) {
        try {
            if (songRepository.existsByTitleAndArtist(title, artist)) {
                return ApiResponse.error("Song already exists in the database: " + title + " by " + artist);
            }

            Song song = new Song(title, artist, file.getOriginalFilename(), file.getBytes());
            songRepository.save(song);
            return ApiResponse.ok("Song uploaded successfully: " + song.getId(), String.valueOf(song.getId()));
        } catch (IOException e) {
            return ApiResponse.error("Could not upload song: " + e.getMessage());
        }
    }

    @GetMapping
    public ApiResponse<List<SongDTO>> getAllSongs() {
        List<SongDTO> dtos = songRepository.findAll().stream()
                .map(song -> new SongDTO(song.getId(), song.getTitle(), song.getArtist(), song.getFilename()))
                .collect(Collectors.toList());
        return ApiResponse.ok(dtos);
    }

    @GetMapping("/search")
    public ApiResponse<List<SongDTO>> searchSongs(@RequestParam String query) {
        // Use Streams and Lambdas (Grade 5) to filter results
        List<SongDTO> results = songRepository.findAll().stream()
                .filter(s -> s.getTitle().toLowerCase().contains(query.toLowerCase()) ||
                        s.getArtist().toLowerCase().contains(query.toLowerCase()))
                .map(song -> new SongDTO(song.getId(), song.getTitle(), song.getArtist(), song.getFilename()))
                .collect(Collectors.toList());
        return ApiResponse.ok(results);
    }

    @GetMapping("/stats")
    public ApiResponse<Map<String, Object>> getStats() {
        // Raw SQL requirement (Grade 4) - directly querying using JdbcTemplate
        String sql = "SELECT COUNT(*) as totalSongs FROM songs";
        Map<String, Object> stats = jdbcTemplate.queryForMap(sql);

        long totalArtists = songRepository.findAll().stream()
                .map(Song::getArtist)
                .distinct()
                .count();
        stats.put("uniqueArtists", totalArtists);

        return ApiResponse.ok(stats);
    }

    @GetMapping("/{id}/stream")
    public ResponseEntity<Resource> streamSong(@PathVariable Long id) {
        return songRepository.findById(id)
                .map(song -> {
                    ByteArrayResource resource = new ByteArrayResource(song.getData());
                    return ResponseEntity.ok()
                            .header(HttpHeaders.CONTENT_DISPOSITION,
                                    "attachment; filename=\"" + song.getFilename() + "\"")
                            .contentLength(song.getData().length)
                            .contentType(MediaType.APPLICATION_OCTET_STREAM)
                            .body((Resource) resource);
                })
                .orElse(ResponseEntity.notFound().build());
    }

    // --- History ---

    @Autowired
    private com.example.musicapp.server.repository.PlayHistoryRepository playHistoryRepository;

    @PostMapping("/history")
    public ApiResponse<String> addToHistory(@RequestParam("songId") Long songId) {
        playHistoryRepository.save(new com.example.musicapp.server.model.PlayHistory(songId));
        return ApiResponse.ok("Added to history", null);
    }

    @GetMapping("/history")
    public ApiResponse<List<SongDTO>> getHistory() {
        List<com.example.musicapp.server.model.PlayHistory> history = playHistoryRepository
                .findTop10ByOrderByPlayedAtDesc();
        List<SongDTO> dtos = history.stream()
                .map(h -> songRepository.findById(h.getSongId()).orElse(null))
                .filter(java.util.Objects::nonNull)
                .map(song -> new SongDTO(song.getId(), song.getTitle(), song.getArtist(), song.getFilename()))
                .collect(Collectors.toList());
        return ApiResponse.ok(dtos);
    }

    public static class SongDTO {
        public Long id;
        public String title;
        public String artist;
        public String filename;

        public SongDTO(Long id, String title, String artist, String filename) {
            this.id = id;
            this.title = title;
            this.artist = artist;
            this.filename = filename;
        }
    }
}
