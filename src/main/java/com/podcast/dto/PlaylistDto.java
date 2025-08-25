// backend/src/main/java/com/podcast/dto/PlaylistDto.java
package com.podcast.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PlaylistDto {
    private Long id;
    private Long userId;
    private String name;
    private String description;
    private Boolean isPublic;
    private Integer playCount;
    private Integer itemsCount;
    private List<PlaylistItemDto> items;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}