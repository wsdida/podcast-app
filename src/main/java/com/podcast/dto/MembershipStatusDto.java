// backend/src/main/java/com/podcast/dto/MembershipStatusDto.java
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
public class MembershipStatusDto {
    private Long userId;
    private MembershipPlanDto currentPlan;
    private LocalDateTime expiryDate;
    private Boolean isActive;
    private List<BenefitDto> benefits;
    private Integer daysRemaining;
}