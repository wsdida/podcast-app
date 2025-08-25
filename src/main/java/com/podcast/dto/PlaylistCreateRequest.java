// backend/src/main/java/com/podcast/dto/PlaylistCreateRequest.java
package com.podcast.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class PlaylistCreateRequest {
    @NotBlank(message = "播放列表名称不能为空")
    private String name;

    private String description;

    private Boolean isPublic = false;
}