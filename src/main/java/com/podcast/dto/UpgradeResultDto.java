// backend/src/main/java/com/podcast/dto/UpgradeResultDto.java
package com.podcast.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UpgradeResultDto {
    private String orderId;
    private String paymentUrl;
    private String paymentMethod;
    private String status; // pending, success, failed, cancelled
    private String message;
}