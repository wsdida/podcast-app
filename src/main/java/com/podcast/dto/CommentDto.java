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
public class CommentDto {
    private Long id;
    private Long userId;
    private UserDto user;
    private Long episodeId;
    private Long parentId;
    private String content;
    private Boolean isApproved;
    private Integer likesCount;
    private List<CommentDto> replies;
    private LocalDateTime createdAt;
}