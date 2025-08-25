// backend/src/main/java/com/podcast/dto/PlaylistUpdateRequest.java
package com.podcast.dto;

import lombok.Data;

@Data
public class PlaylistUpdateRequest {
    private String name;
    private String description;
    private Boolean isPublic;
}