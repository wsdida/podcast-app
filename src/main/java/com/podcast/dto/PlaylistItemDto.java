// backend/src/main/java/com/podcast/dto/PlaylistItemDto.java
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
public class PlaylistItemDto {
    private Long id;
    private Long playlistId;
    private EpisodeDto episode;
    private Integer sortOrder;
    private LocalDateTime addedAt;
}