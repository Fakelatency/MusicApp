package com.example.musicapp.client.service;

import com.example.musicapp.client.model.ApiResponse;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.File;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.util.Collections;
import java.util.List;
import java.util.Map;

public class ApiService {

    private static final String BASE_URL = "http://localhost:8080/api/songs";
    private final HttpClient client = HttpClient.newHttpClient();
    private final ObjectMapper mapper = new ObjectMapper();

    public List<Map<String, Object>> getSongs() {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL))
                .GET()
                .build();

        try {
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() == 200) {
                ApiResponse<List<Map<String, Object>>> apiResponse = mapper.readValue(
                    response.body(), 
                    new TypeReference<ApiResponse<List<Map<String, Object>>>>() {}
                );
                return apiResponse.isSuccess() ? apiResponse.getData() : Collections.emptyList();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return Collections.emptyList();
    }

    public ApiResponse<String> uploadSong(File file, String title, String artist) {
        try {
            String boundary = "---ContentBoundary" + System.currentTimeMillis();
            String lineFeeds = "\r\n";

            StringBuilder body = new StringBuilder();

            body.append("--").append(boundary).append(lineFeeds);
            body.append("Content-Disposition: form-data; name=\"title\"").append(lineFeeds).append(lineFeeds);
            body.append(title).append(lineFeeds);

            body.append("--").append(boundary).append(lineFeeds);
            body.append("Content-Disposition: form-data; name=\"artist\"").append(lineFeeds).append(lineFeeds);
            body.append(artist).append(lineFeeds);

            body.append("--").append(boundary).append(lineFeeds);
            body.append("Content-Disposition: form-data; name=\"file\"; filename=\"").append(file.getName())
                    .append("\"").append(lineFeeds);
            body.append("Content-Type: audio/mpeg").append(lineFeeds).append(lineFeeds);

            byte[] fileBytes = Files.readAllBytes(file.toPath());
            byte[] headerBytes = body.toString().getBytes();
            byte[] footerBytes = (lineFeeds + "--" + boundary + "--" + lineFeeds).getBytes();

            byte[] allBytes = new byte[headerBytes.length + fileBytes.length + footerBytes.length];
            System.arraycopy(headerBytes, 0, allBytes, 0, headerBytes.length);
            System.arraycopy(fileBytes, 0, allBytes, headerBytes.length, fileBytes.length);
            System.arraycopy(footerBytes, 0, allBytes, headerBytes.length + fileBytes.length, footerBytes.length);

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(BASE_URL + "/upload"))
                    .header("Content-Type", "multipart/form-data; boundary=" + boundary)
                    .POST(HttpRequest.BodyPublishers.ofByteArray(allBytes))
                    .build();

            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() == 200) {
                return mapper.readValue(response.body(), new TypeReference<ApiResponse<String>>() {});
            } else {
                return ApiResponse.error("Server returned status: " + response.statusCode());
            }

        } catch (Exception e) {
            e.printStackTrace();
            return ApiResponse.error("Connection error: " + e.getMessage());
        }
    }

    public String getStreamUrl(Long id) {
        return BASE_URL + "/" + id + "/stream";
    }

    public void addToHistory(Long songId) {
        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(BASE_URL + "/history?songId=" + songId))
                    .POST(HttpRequest.BodyPublishers.noBody())
                    .build();
            client.send(request, HttpResponse.BodyHandlers.ofString());
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public List<Map<String, Object>> getHistory() {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + "/history"))
                .GET()
                .build();

        try {
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() == 200) {
                ApiResponse<List<Map<String, Object>>> apiResponse = mapper.readValue(
                    response.body(), 
                    new TypeReference<ApiResponse<List<Map<String, Object>>>>() {}
                );
                return apiResponse.isSuccess() ? apiResponse.getData() : Collections.emptyList();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return Collections.emptyList();
    }
}

