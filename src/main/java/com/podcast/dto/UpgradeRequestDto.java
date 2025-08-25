// backend/src/main/java/com/podcast/dto/UpgradeRequestDto.java
package com.podcast.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class UpgradeRequestDto {
    @NotNull(message = "会员计划ID不能为空")
    private Long planId;

    private String paymentMethod = "alipay"; // alipay, wechat, stripe

    private String returnUrl; // 支付成功后跳转地址

    private String cancelUrl; // 支付取消后跳转地址
}