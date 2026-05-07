package com.example.music.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LyricsResponse {
    private String trackId;
    private String artist;
    private String title;
    private String lyrics;
    private String source;       // "LIVE" or "FALLBACK"
    private String circuitState; // "CLOSED", "OPEN", "HALF_OPEN"
    private long responseTimeMs;
}
