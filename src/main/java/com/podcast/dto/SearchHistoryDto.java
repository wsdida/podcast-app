// backend/src/main/java/com/podcast/dto/SearchHistoryDto.java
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
public class SearchHistoryDto {
    private Long id;
    private Long userId;
    private String keyword;
    private Integer searchCount;
    private LocalDateTime lastSearched;
    private LocalDateTime createdAt;
}