// backend/src/main/java/com/podcast/dto/InteractionRequest.java
package com.podcast.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class InteractionRequest {
    // 订阅请求
    public static class SubscriptionRequest {
        @NotNull(message = "播客ID不能为空")
        private Long podcastId;
    }

    // 收藏请求
    public static class FavoriteRequest {
        @NotNull(message = "单集ID不能为空")
        private Long episodeId;
    }

    // 评论请求
    public static class CommentRequest {
        @NotNull(message = "单集ID不能为空")
        private Long episodeId;

        private Long parentId;

        @NotBlank(message = "评论内容不能为空")
        private String content;
    }

    // 评分请求
    public static class RatingRequest {
        @NotNull(message = "播客ID不能为空")
        private Long podcastId;

        @Min(value = 1, message = "评分必须在1-5之间")
        @Max(value = 5, message = "评分必须在1-5之间")
        private Integer rating;

        private String review;
    }
}