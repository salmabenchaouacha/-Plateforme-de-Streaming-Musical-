package com.example.music.controller;

import com.example.music.dto.LyricsResponse;
import com.example.music.service.LyricsService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * REST API for lyrics retrieval (Circuit Breaker: lyrics-service).
 */
@RestController
@RequestMapping("/api/lyrics")
@RequiredArgsConstructor
public class LyricsController {

    private final LyricsService lyricsService;

    /**
     * GET /api/lyrics/{trackId}
     * Fetch lyrics for a given track. Protected by Circuit Breaker.
     */
    @GetMapping("/{trackId}")
    public ResponseEntity<LyricsResponse> getLyrics(@PathVariable String trackId) {
        return ResponseEntity.ok(lyricsService.getLyrics(trackId));
    }

    /**
     * GET /api/lyrics/status
     * Returns the current state of the Circuit Breaker and call counter.
     */
    @GetMapping("/status")
    public ResponseEntity<Map<String, Object>> getStatus() {
        return ResponseEntity.ok(Map.of(
                "circuitState", lyricsService.getCircuitState(),
                "callCount", lyricsService.getCallCount(),
                "description", "Circuit Breaker: lyrics-service | Threshold: 50% failure rate"
        ));
    }

    /**
     * POST /api/lyrics/reset
     * Resets the internal call counter (for demo purposes).
     */
    @PostMapping("/reset")
    public ResponseEntity<Map<String, String>> reset() {
        lyricsService.resetCallCounter();
        return ResponseEntity.ok(Map.of(
                "message", "Call counter reset successfully",
                "circuitState", lyricsService.getCircuitState()
        ));
    }
}
