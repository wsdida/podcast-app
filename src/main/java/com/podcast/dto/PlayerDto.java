// backend/src/main/java/com/podcast/dto/PlayerDto.java
package com.podcast.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PlayerDto {
    private Long episodeId;
    private Long userId;
    private Integer progress;
    private Boolean isPlaying;
    private String action; // play, pause, stop
    private Integer duration; // play, pause, stop
}