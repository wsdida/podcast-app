// backend/src/main/java/com/podcast/dto/RatingDto.java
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
public class RatingDto {
    private Long id;
    private Long userId;
    private Long podcastId;
    private Integer rating;
    private String review;
    private LocalDateTime createdAt;
}