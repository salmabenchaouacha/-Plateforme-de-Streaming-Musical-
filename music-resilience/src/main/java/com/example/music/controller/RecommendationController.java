package com.example.music.controller;

import com.example.music.dto.RecommendationResponse;
import com.example.music.service.RecommendationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * REST API for music recommendations (Circuit Breaker: recommendations-service).
 */
@RestController
@RequestMapping("/api/recommendations")
@RequiredArgsConstructor
public class RecommendationController {

    private final RecommendationService recommendationService;

    /**
     * GET /api/recommendations/{userId}
     * Fetch personalized recommendations. Protected by Circuit Breaker (60% threshold).
     */
    @GetMapping("/{userId}")
    public ResponseEntity<RecommendationResponse> getRecommendations(@PathVariable String userId) {
        return ResponseEntity.ok(recommendationService.getRecommendations(userId));
    }

    /**
     * GET /api/recommendations/status
     * Returns Circuit Breaker state for the recommendation engine.
     */
    @GetMapping("/status")
    public ResponseEntity<Map<String, Object>> getStatus() {
        return ResponseEntity.ok(Map.of(
                "circuitState", recommendationService.getCircuitState(),
                "description", "Circuit Breaker: recommendations-service | Threshold: 60% failure rate"
        ));
    }
}
