// backend/src/main/java/com/podcast/dto/SubscriptionDto.java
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
public class SubscriptionDto {
    private Long id;
    private Long userId;
    private PodcastDto podcast;
    private Boolean isActive;
    private LocalDateTime createdAt;
}