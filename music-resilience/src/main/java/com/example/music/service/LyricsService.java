package com.example.music.service;

import com.example.music.dto.LyricsResponse;
import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import java.util.concurrent.atomic.AtomicInteger;

@Service
public class LyricsService {

    private static final Logger log = LoggerFactory.getLogger(LyricsService.class);
    private final CircuitBreakerRegistry circuitBreakerRegistry;
    private final AtomicInteger callCounter = new AtomicInteger(0);

    public LyricsService(CircuitBreakerRegistry circuitBreakerRegistry) {
        this.circuitBreakerRegistry = circuitBreakerRegistry;
    }

    @CircuitBreaker(name = "lyrics-service", fallbackMethod = "lyricsFallback")
    public LyricsResponse getLyrics(String trackId) {
        long start = System.currentTimeMillis();
        int count = callCounter.incrementAndGet();

        log.info("Fetching lyrics for track: {} (call #{})", trackId, count);

        if (count % 3 == 0) {
            log.warn("Simulating API failure for call #{}", count);
            throw new RuntimeException("External Lyrics API unavailable (HTTP 503)");
        }

        if (count % 4 == 0) {
            try {
                log.info("Simulating slow response (800ms)");
                Thread.sleep(800);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }

        return LyricsResponse.builder()
                .trackId(trackId)
                .artist("Daft Punk")
                .title("Get Lucky")
                .lyrics("We're up all night to get lucky...")
                .source("LIVE")
                .circuitState(getCircuitState())
                .responseTimeMs(System.currentTimeMillis() - start)
                .build();
    }

    public LyricsResponse lyricsFallback(String trackId, Exception ex) {
        log.warn("FALLBACK triggered for track: {} | Reason: {}", trackId, ex.getMessage());
        return LyricsResponse.builder()
                .trackId(trackId)
                .artist("Unknown")
                .title("Unknown")
                .lyrics("[Lyrics temporarily unavailable]")
                .source("FALLBACK")
                .circuitState(getCircuitState())
                .responseTimeMs(0)
                .build();
    }

    public String getCircuitState() {
        try {
            return circuitBreakerRegistry.circuitBreaker("lyrics-service").getState().name();
        } catch (Exception e) {
            return "UNKNOWN";
        }
    }

    public void resetCallCounter() { callCounter.set(0); }
    public int getCallCount() { return callCounter.get(); }
}