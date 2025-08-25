package com.podcast.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
// backend/src/main/java/com/podcast/dto/EpisodeDto.java
// 确保 EpisodeDto 有所有必要的字段

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EpisodeDto {
    private Long id;
    private Long podcastId;
    private String title;
    private String description;
    private String audioUrl;
    private Long audioLength;
    private String audioType;
    private Integer duration;
    private String guid;
    private String linkUrl;
    private Boolean explicit;
    private LocalDateTime publishDate;
    private Integer season;
    private Integer episodeNumber;
    private String episodeType;
    private Boolean isFavorite;
    private Boolean isPlayed;
    private Integer playProgress;
    private String imageUrl;
    private String podcastTitle;
    private String podcastAuthor;
    private String podcastImageUrl;
    private LocalDateTime createdAt;

    // getter和setter方法由Lombok自动生成
}