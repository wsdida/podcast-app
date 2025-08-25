// backend/src/main/java/com/podcast/dto/MembershipPlanDto.java
package com.podcast.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MembershipPlanDto {
    private Long id;
    private String name;
    private String description;
    private String code;
    private BigDecimal price;
    private Integer durationDays;
    private Boolean isActive;
    private Integer sortOrder;
    private List<BenefitDto> benefits;
    private LocalDateTime createdAt;
}