// backend/src/main/java/com/podcast/dto/SyncResult.java
package com.podcast.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SyncResult {
    private Boolean success;
    private Integer newEpisodes;
    private Integer updatedEpisodes;
    private String message;
    private Long podcastId;
    private String podcastTitle;

    public static SyncResult success(Long podcastId, String podcastTitle, int newEpisodes, int updatedEpisodes) {
        return SyncResult.builder()
                .success(true)
                .podcastId(podcastId)
                .podcastTitle(podcastTitle)
                .newEpisodes(newEpisodes)
                .updatedEpisodes(updatedEpisodes)
                .message("同步成功")
                .build();
    }

    public static SyncResult failure(String message) {
        return SyncResult.builder()
                .success(false)
                .message(message)
                .build();
    }
}