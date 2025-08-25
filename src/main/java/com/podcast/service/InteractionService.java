// backend/src/main/java/com/podcast/service/InteractionService.java
package com.podcast.service;

import com.podcast.dto.*;
import com.podcast.model.User;
import org.springframework.data.domain.Pageable;

public interface InteractionService {
    SubscriptionDto subscribePodcast(Long userId, Long podcastId);
    void unsubscribePodcast(Long userId, Long podcastId);
    PaginationDto<SubscriptionDto> getUserSubscriptions(Long userId, Pageable pageable);

    FavoriteDto addFavorite(Long userId, Long episodeId);
    void removeFavorite(Long userId, Long episodeId);
    PaginationDto<FavoriteDto> getUserFavorites(Long userId, Pageable pageable);
    boolean isFavorite(Long userId, Long episodeId);  // 确保这个方法存在

    CommentDto postComment(Long userId, Long episodeId, Long parentId, String content);
    PaginationDto<CommentDto> getEpisodeComments(Long episodeId, Pageable pageable);
    void deleteComment(Long userId, Long commentId);
    CommentDto likeComment(Long userId, Long commentId);

    RatingDto submitRating(Long userId, Long podcastId, Integer rating, String review);
    RatingDto getUserRating(Long userId, Long podcastId);
    Double getAverageRating(Long podcastId);
    Long getRatingCount(Long podcastId);

}