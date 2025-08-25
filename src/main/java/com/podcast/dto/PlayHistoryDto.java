// backend/src/main/java/com/podcast/dto/PlayHistoryDto.java
package com.podcast.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PlayHistoryDto {
    private Long id;
    private Long userId;
    private EpisodeDto episode;
    private Integer progress;
    private Integer duration;
    private Boolean isCompleted;
    private LocalDateTime playedAt;
    private LocalDateTime createdAt;
}