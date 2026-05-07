package com.example.music.controller;

import com.example.music.dto.PlaylistResponse;
import com.example.music.service.PlaylistService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * REST API for playlist management (Bulkhead: playlist-processing).
 */
@RestController
@RequestMapping("/api/playlists")
@RequiredArgsConstructor
public class PlaylistController {

    private final PlaylistService playlistService;

    /**
     * POST /api/playlists/{playlistId}/tracks/{trackId}
     * Add a track to a playlist. Protected by Semaphore Bulkhead (max 3 concurrent).
     */
    @PostMapping("/{playlistId}/tracks/{trackId}")
    public ResponseEntity<PlaylistResponse> addTrack(
            @PathVariable String playlistId,
            @PathVariable String trackId) {
        return ResponseEntity.ok(playlistService.addTrackToPlaylist(playlistId, trackId));
    }

    /**
     * POST /api/playlists/{playlistId}/load-test/{n}
     * Fire N concurrent track-add requests to demonstrate Bulkhead behavior.
     */
    @PostMapping("/{playlistId}/load-test/{n}")
    public ResponseEntity<List<PlaylistResponse>> loadTest(
            @PathVariable String playlistId,
            @PathVariable int n) {
        List<PlaylistResponse> results = playlistService.runLoadTest(playlistId, n);
        return ResponseEntity.ok(results);
    }

    /**
     * GET /api/playlists/bulkhead-status
     * Returns Bulkhead metrics (available permits, max capacity).
     */
    @GetMapping("/bulkhead-status")
    public ResponseEntity<Map<String, String>> bulkheadStatus() {
        return ResponseEntity.ok(Map.of(
                "status", playlistService.getBulkheadStatus(),
                "description", "Semaphore Bulkhead: playlist-processing | Max concurrent calls: 3"
        ));
    }
}
