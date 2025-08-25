package com.podcast.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

@Data
public class RssSubscribeRequest {
    @NotBlank(message = "RSS URL不能为空")
    @Pattern(regexp = "^(https?|ftp)://[^\s/$.?#].[^\s]*$", message = "请输入有效的URL")
    private String rssUrl;
}