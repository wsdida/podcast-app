// backend/src/main/java/com/podcast/dto/BenefitDto.java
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
public class BenefitDto {
    private Long id;
    private String name;
    private String description;
    private String icon;
    private Boolean isActive;
    private LocalDateTime createdAt;
}