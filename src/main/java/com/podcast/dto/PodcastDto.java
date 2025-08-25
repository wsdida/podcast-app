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
public class PodcastDto {
    private Long id;
    private String title;
    private String description;
    private String author;
    private String imageUrl;
    private String rssUrl;
    private String websiteUrl;
    private String language;
    private Boolean explicit;
    private CategoryDto category;
    private Long subscriberCount;
    private Long episodeCount;
    private Double rating;
    private Boolean isSubscribed;
    private LocalDateTime lastSync;
    private LocalDateTime createdAt;
}