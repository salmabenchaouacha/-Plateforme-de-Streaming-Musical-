package com.example.music.service;

import com.example.music.dto.PlaylistResponse;
import io.github.resilience4j.bulkhead.BulkheadRegistry;
import io.github.resilience4j.bulkhead.annotation.Bulkhead;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Service
public class PlaylistService {

    private static final Logger log = LoggerFactory.getLogger(PlaylistService.class);
    private final BulkheadRegistry bulkheadRegistry;

    public PlaylistService(BulkheadRegistry bulkheadRegistry) {
        this.bulkheadRegistry = bulkheadRegistry;
    }

    @Bulkhead(name = "playlist-processing", fallbackMethod = "playlistFallback")
    public PlaylistResponse addTrackToPlaylist(String playlistId, String trackId) {
        long start = System.currentTimeMillis();
        log.info("Processing track {} → playlist {} [Thread: {}]",
                trackId, playlistId, Thread.currentThread().getName());

        try {
            Thread.sleep(2000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        return PlaylistResponse.builder()
                .playlistId(playlistId)
                .trackId(trackId)
                .status("ACCEPTED")
                .message("Track successfully added to playlist")
                .processingTimeMs(System.currentTimeMillis() - start)
                .build();
    }

    public PlaylistResponse playlistFallback(String playlistId, String trackId, Exception ex) {
        log.warn("BULKHEAD FULL: rejecting track {} for playlist {}", trackId, playlistId);
        return PlaylistResponse.builder()
                .playlistId(playlistId)
                .trackId(trackId)
                .status("REJECTED")
                .message("System at capacity — please retry in a few seconds")
                .processingTimeMs(0)
                .build();
    }

    public List<PlaylistResponse> runLoadTest(String playlistId, int n) {
        ExecutorService executor = Executors.newFixedThreadPool(n);
        List<CompletableFuture<PlaylistResponse>> futures = new ArrayList<>();

        for (int i = 0; i < n; i++) {
            String trackId = "TRACK-" + String.format("%03d", i + 1);
            futures.add(CompletableFuture.supplyAsync(
                    () -> addTrackToPlaylist(playlistId, trackId), executor));
        }

        List<PlaylistResponse> results = futures.stream()
                .map(CompletableFuture::join)
                .toList();

        executor.shutdown();
        return results;
    }

    public String getBulkheadStatus() {
        try {
            var bh = bulkheadRegistry.bulkhead("playlist-processing");
            return String.format("Available permits: %d / Max: %d",
                    bh.getMetrics().getAvailableConcurrentCalls(),
                    bh.getBulkheadConfig().getMaxConcurrentCalls());
        } catch (Exception e) {
            return "Bulkhead metrics unavailable";
        }
    }
}