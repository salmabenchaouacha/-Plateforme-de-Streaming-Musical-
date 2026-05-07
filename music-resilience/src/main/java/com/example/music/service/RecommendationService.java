package com.example.music.service;

import com.example.music.dto.RecommendationResponse;
import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class RecommendationService {

    private static final Logger log = LoggerFactory.getLogger(RecommendationService.class);
    private final CircuitBreakerRegistry circuitBreakerRegistry;
    private int callCount = 0;

    public RecommendationService(CircuitBreakerRegistry circuitBreakerRegistry) {
        this.circuitBreakerRegistry = circuitBreakerRegistry;
    }

    @CircuitBreaker(name = "recommendations-service", fallbackMethod = "recommendationFallback")
    public RecommendationResponse getRecommendations(String userId) {
        callCount++;
        log.info("Fetching ML recommendations for user: {} (call #{})", userId, callCount);

        if (callCount % 5 == 0 || callCount % 5 == 1 || callCount % 5 == 2) {
            throw new RuntimeException("ML Recommendation Engine timeout (HTTP 504)");
        }

        return RecommendationResponse.builder()
                .userId(userId)
                .recommendations(List.of(
                        RecommendationResponse.TrackSuggestion.builder()
                                .trackId("TRK-001").title("Starboy")
                                .artist("The Weeknd").genre("R&B").matchScore(0.95)
                                .build(),
                        RecommendationResponse.TrackSuggestion.builder()
                                .trackId("TRK-002").title("Blinding Lights")
                                .artist("The Weeknd").genre("Synth-pop").matchScore(0.91)
                                .build(),
                        RecommendationResponse.TrackSuggestion.builder()
                                .trackId("TRK-003").title("Save Your Tears")
                                .artist("The Weeknd").genre("Pop").matchScore(0.88)
                                .build()
                ))
                .source("LIVE")
                .circuitState(getCircuitState())
                .build();
    }

    public RecommendationResponse recommendationFallback(String userId, Exception ex) {
        log.warn("FALLBACK for user: {} | Reason: {}", userId, ex.getMessage());
        return RecommendationResponse.builder()
                .userId(userId)
                .recommendations(List.of(
                        RecommendationResponse.TrackSuggestion.builder()
                                .trackId("POPULAR-001").title("Flowers")
                                .artist("Miley Cyrus").genre("Pop").matchScore(0.70)
                                .build(),
                        RecommendationResponse.TrackSuggestion.builder()
                                .trackId("POPULAR-002").title("Anti-Hero")
                                .artist("Taylor Swift").genre("Pop").matchScore(0.68)
                                .build()
                ))
                .source("FALLBACK (Popular Charts)")
                .circuitState(getCircuitState())
                .build();
    }

    public String getCircuitState() {
        try {
            return circuitBreakerRegistry.circuitBreaker("recommendations-service").getState().name();
        } catch (Exception e) {
            return "UNKNOWN";
        }
    }
}