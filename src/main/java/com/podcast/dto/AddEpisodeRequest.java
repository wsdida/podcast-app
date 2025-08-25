// backend/src/main/java/com/podcast/dto/AddEpisodeRequest.java
package com.podcast.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class AddEpisodeRequest {
    @NotNull(message = "单集ID不能为空")
    private Long episodeId;
}