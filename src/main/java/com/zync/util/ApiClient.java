package com.zync.util;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.net.URI;
import java.net.http.*;
import java.time.Duration;

/**
 * Thin HTTP client wrapper.
 * JavaFX controllers use this to call the embedded Spring Boot API on localhost:8080.
 */
@Component
@RequiredArgsConstructor
public class ApiClient {

    private static final String BASE = "http://localhost:8080";
    private final SessionState session;

    private final HttpClient http = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(10))
            .build();

    private final ObjectMapper mapper = new ObjectMapper()
            .registerModule(new JavaTimeModule());

    // ── GET ───────────────────────────────────────────────────────────────────

    public <T> T get(String path, Class<T> type) throws Exception {
        HttpRequest req = HttpRequest.newBuilder()
                .uri(URI.create(BASE + path))
                .header("Authorization", session.bearerToken())
                .header("Content-Type", "application/json")
                .GET()
                .build();
        HttpResponse<String> res = http.send(req, HttpResponse.BodyHandlers.ofString());
        checkStatus(res);
        if (type == String.class) { @SuppressWarnings("unchecked") T r = (T) res.body(); return r; }
        return mapper.readValue(res.body(), type);
    }

    public <T> T get(String path, com.fasterxml.jackson.core.type.TypeReference<T> type) throws Exception {
        HttpRequest req = HttpRequest.newBuilder()
                .uri(URI.create(BASE + path))
                .header("Authorization", session.bearerToken())
                .GET()
                .build();
        HttpResponse<String> res = http.send(req, HttpResponse.BodyHandlers.ofString());
        checkStatus(res);
        return mapper.readValue(res.body(), type);
    }

    // ── POST ──────────────────────────────────────────────────────────────────

    public <T> T post(String path, Object body, Class<T> type) throws Exception {
        String json = mapper.writeValueAsString(body);
        HttpRequest req = HttpRequest.newBuilder()
                .uri(URI.create(BASE + path))
                .header("Authorization", session.bearerToken())
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(json))
                .build();
        HttpResponse<String> res = http.send(req, HttpResponse.BodyHandlers.ofString());
        checkStatus(res);
        return mapper.readValue(res.body(), type);
    }

    // ── PUT ───────────────────────────────────────────────────────────────────

    public <T> T put(String path, Object body, Class<T> type) throws Exception {
        String json = mapper.writeValueAsString(body);
        HttpRequest req = HttpRequest.newBuilder()
                .uri(URI.create(BASE + path))
                .header("Authorization", session.bearerToken())
                .header("Content-Type", "application/json")
                .PUT(HttpRequest.BodyPublishers.ofString(json))
                .build();
        HttpResponse<String> res = http.send(req, HttpResponse.BodyHandlers.ofString());
        checkStatus(res);
        return mapper.readValue(res.body(), type);
    }

    // ── DELETE ────────────────────────────────────────────────────────────────

    public void delete(String path) throws Exception {
        HttpRequest req = HttpRequest.newBuilder()
                .uri(URI.create(BASE + path))
                .header("Authorization", session.bearerToken())
                .DELETE()
                .build();
        HttpResponse<String> res = http.send(req, HttpResponse.BodyHandlers.ofString());
        checkStatus(res);
    }

    private void checkStatus(HttpResponse<String> res) {
        if (res.statusCode() >= 400) {
            throw new RuntimeException("API error " + res.statusCode() + ": " + res.body());
        }
    }
}
