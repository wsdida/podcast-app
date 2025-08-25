// backend/src/main/java/com/podcast/dto/UserStatsDto.java
package com.podcast.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserStatsDto {
    private Long userId;
    private Long podcastCount;
    private Long episodeCount;
    private Long favoriteCount;
    private Long playlistCount;
    private Long listeningTime; // 单位：秒
    private Long subscriptionCount;
}