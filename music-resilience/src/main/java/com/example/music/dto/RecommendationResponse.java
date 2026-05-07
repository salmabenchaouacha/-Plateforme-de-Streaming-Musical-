package com.example.music.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RecommendationResponse {
    private String userId;
    private List<TrackSuggestion> recommendations;
    private String source;
    private String circuitState;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class TrackSuggestion {
        private String trackId;
        private String title;
        private String artist;
        private String genre;
        private double matchScore;
    }
}
