package com.example.music.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PlaylistResponse {
    private String playlistId;
    private String trackId;
    private String status;   // "ACCEPTED" or "REJECTED"
    private String message;
    private long processingTimeMs;
}
