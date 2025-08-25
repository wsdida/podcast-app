// backend/src/main/java/com/podcast/service/impl/InteractionServiceImpl.java
package com.podcast.service.impl;

import com.podcast.dto.*;
import com.podcast.model.*;
import com.podcast.repository.*;
import com.podcast.service.InteractionService;
import com.podcast.service.PodcastService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class InteractionServiceImpl implements InteractionService {

    private final SubscriptionRepository subscriptionRepository;
    private final FavoriteRepository favoriteRepository;
    private final CommentRepository commentRepository;
    private final RatingRepository ratingRepository;
    private final PodcastRepository podcastRepository;
    private final EpisodeRepository episodeRepository;
    private final UserRepository userRepository;
    private final PodcastServiceImpl podcastService;
    @Override
    public SubscriptionDto subscribePodcast(Long userId, Long podcastId) {
        log.info("用户订阅播客: userId={}, podcastId={}", userId, podcastId);

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("用户不存在"));

        Podcast podcast = podcastRepository.findById(podcastId)
                .orElseThrow(() -> new RuntimeException("播客不存在"));

        // 检查是否已经订阅
        Subscription existingSubscription = subscriptionRepository
                .findByUserAndPodcast(user, podcast).orElse(null);

        if (existingSubscription != null && existingSubscription.getActive()) {
            log.info("用户已订阅该播客");
            return convertToSubscriptionDto(existingSubscription);
        }

        // 创建或更新订阅
        Subscription subscription = Subscription.builder()
                .user(user)
                .podcast(podcast)
                .active(true)
                .createdAt(existingSubscription != null ? existingSubscription.getCreatedAt() : LocalDateTime.now())
                .build();

        if (existingSubscription != null) {
            subscription.setId(existingSubscription.getId());
        }

        Subscription savedSubscription = subscriptionRepository.save(subscription);
        log.info("播客订阅成功: subscriptionId={}", savedSubscription.getId());

        return convertToSubscriptionDto(savedSubscription);
    }

    @Override
    public void unsubscribePodcast(Long userId, Long podcastId) {
        log.info("用户取消订阅播客: userId={}, podcastId={}", userId, podcastId);

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("用户不存在"));

        Podcast podcast = podcastRepository.findById(podcastId)
                .orElseThrow(() -> new RuntimeException("播客不存在"));

        Subscription subscription = subscriptionRepository
                .findByUserAndPodcast(user, podcast)
                .orElseThrow(() -> new RuntimeException("未订阅该播客"));

        subscription.setActive(false);
        subscriptionRepository.save(subscription);

        log.info("播客取消订阅成功: subscriptionId={}", subscription.getId());
    }

    @Override
    @Transactional(readOnly = true)
    public PaginationDto<SubscriptionDto> getUserSubscriptions(Long userId, Pageable pageable) {
        log.info("获取用户订阅列表: userId={}", userId);

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("用户不存在"));

        Page<Subscription> subscriptionPage = subscriptionRepository
                .findByUserAndActiveTrueOrderByCreatedAtDesc(user, pageable);

        List<SubscriptionDto> subscriptionDtos = subscriptionPage.getContent().stream()
                .map(this::convertToSubscriptionDto)
                .collect(Collectors.toList());

        return PaginationDto.<SubscriptionDto>builder()
                .content(subscriptionDtos)
                .page(subscriptionPage.getNumber())
                .size(subscriptionPage.getSize())
                .totalElements(subscriptionPage.getTotalElements())
                .totalPages(subscriptionPage.getTotalPages())
                .first(subscriptionPage.isFirst())
                .last(subscriptionPage.isLast())
                .build();
    }

    @Override
    public FavoriteDto addFavorite(Long userId, Long episodeId) {
        log.info("用户收藏单集: userId={}, episodeId={}", userId, episodeId);

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("用户不存在"));

        Episode episode = episodeRepository.findById(episodeId)
                .orElseThrow(() -> new RuntimeException("单集不存在"));

        // 检查是否已经收藏
        if (favoriteRepository.existsByUserAndEpisode(user, episode)) {
            throw new RuntimeException("已收藏该单集");
        }

        Favorite favorite = Favorite.builder()
                .user(user)
                .episode(episode)
                .build();

        Favorite savedFavorite = favoriteRepository.save(favorite);
        log.info("单集收藏成功: favoriteId={}", savedFavorite.getId());

        return convertToFavoriteDto(savedFavorite);
    }

    @Override
    public void removeFavorite(Long userId, Long episodeId) {
        log.info("用户取消收藏单集: userId={}, episodeId={}", userId, episodeId);

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("用户不存在"));

        Episode episode = episodeRepository.findById(episodeId)
                .orElseThrow(() -> new RuntimeException("单集不存在"));

        Favorite favorite = favoriteRepository.findByUserAndEpisode(user, episode)
                .orElseThrow(() -> new RuntimeException("未收藏该单集"));

        favoriteRepository.delete(favorite);
        log.info("单集取消收藏成功: favoriteId={}", favorite.getId());
    }

    @Override
    @Transactional(readOnly = true)
    public PaginationDto<FavoriteDto> getUserFavorites(Long userId, Pageable pageable) {
        log.info("获取用户收藏列表: userId={}", userId);

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("用户不存在"));

        Page<Favorite> favoritePage = favoriteRepository
                .findByUserOrderByCreatedAtDesc(user, pageable);

        List<FavoriteDto> favoriteDtos = favoritePage.getContent().stream()
                .map(this::convertToFavoriteDto)
                .collect(Collectors.toList());

        return PaginationDto.<FavoriteDto>builder()
                .content(favoriteDtos)
                .page(favoritePage.getNumber())
                .size(favoritePage.getSize())
                .totalElements(favoritePage.getTotalElements())
                .totalPages(favoritePage.getTotalPages())
                .first(favoritePage.isFirst())
                .last(favoritePage.isLast())
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public boolean isFavorite(Long userId, Long episodeId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("用户不存在"));

        Episode episode = episodeRepository.findById(episodeId)
                .orElseThrow(() -> new RuntimeException("单集不存在"));

        return favoriteRepository.existsByUserAndEpisode(user, episode);
    }

    @Override
    public CommentDto postComment(Long userId, Long episodeId, Long parentId, String content) {
        log.info("用户发表评论: userId={}, episodeId={}, parentId={}", userId, episodeId, parentId);

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("用户不存在"));

        Episode episode = episodeRepository.findById(episodeId)
                .orElseThrow(() -> new RuntimeException("单集不存在"));

        Comment parentComment = null;
        if (parentId != null) {
            parentComment = commentRepository.findById(parentId)
                    .orElseThrow(() -> new RuntimeException("父评论不存在"));
        }

        Comment comment = Comment.builder()
                .user(user)
                .episode(episode)
                .parent(parentComment)
                .content(content)
                .approved(true) // 默认审核通过
                .likesCount(0)
                .build();

        Comment savedComment = commentRepository.save(comment);
        log.info("评论发表成功: commentId={}", savedComment.getId());

        return convertToCommentDto(savedComment);
    }

    @Override
    @Transactional(readOnly = true)
    public PaginationDto<CommentDto> getEpisodeComments(Long episodeId, Pageable pageable) {
        log.info("获取单集评论: episodeId={}", episodeId);

        Episode episode = episodeRepository.findById(episodeId)
                .orElseThrow(() -> new RuntimeException("单集不存在"));

        Page<Comment> commentPage = commentRepository
                .findApprovedRootCommentsByEpisodeId(episodeId, pageable);

        List<CommentDto> commentDtos = commentPage.getContent().stream()
                .map(this::convertToCommentDtoWithReplies)
                .collect(Collectors.toList());

        return PaginationDto.<CommentDto>builder()
                .content(commentDtos)
                .page(commentPage.getNumber())
                .size(commentPage.getSize())
                .totalElements(commentPage.getTotalElements())
                .totalPages(commentPage.getTotalPages())
                .first(commentPage.isFirst())
                .last(commentPage.isLast())
                .build();
    }

    @Override
    public void deleteComment(Long userId, Long commentId) {
        log.info("用户删除评论: userId={}, commentId={}", userId, commentId);

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("用户不存在"));

        Comment comment = commentRepository.findById(commentId)
                .orElseThrow(() -> new RuntimeException("评论不存在"));

        // 检查权限
        if (!comment.getUser().getId().equals(userId) &&
                !user.getMemberLevel().equals(2)) { // 只有管理员可以删除他人评论
            throw new RuntimeException("无权限删除该评论");
        }

        commentRepository.delete(comment);
        log.info("评论删除成功: commentId={}", commentId);
    }

    @Override
    public CommentDto likeComment(Long userId, Long commentId) {
        log.info("用户点赞评论: userId={}, commentId={}", userId, commentId);

        Comment comment = commentRepository.findById(commentId)
                .orElseThrow(() -> new RuntimeException("评论不存在"));

        comment.setLikesCount(comment.getLikesCount() + 1);
        Comment updatedComment = commentRepository.save(comment);

        log.info("评论点赞成功: commentId={}, likes={}", commentId, updatedComment.getLikesCount());
        return convertToCommentDto(updatedComment);
    }

    @Override
    public RatingDto submitRating(Long userId, Long podcastId, Integer rating, String review) {
        log.info("用户提交评分: userId={}, podcastId={}, rating={}", userId, podcastId, rating);

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("用户不存在"));

        Podcast podcast = podcastRepository.findById(podcastId)
                .orElseThrow(() -> new RuntimeException("播客不存在"));

        // 检查是否已经评分
        Rating existingRating = ratingRepository.findByUserAndPodcast(user, podcast).orElse(null);

        Rating ratingEntity;
        if (existingRating != null) {
            // 更新现有评分
            existingRating.setRating(rating);
            existingRating.setReview(review);
            ratingEntity = ratingRepository.save(existingRating);
        } else {
            // 创建新评分
            ratingEntity = Rating.builder()
                    .user(user)
                    .podcast(podcast)
                    .rating(rating)
                    .review(review)
                    .build();
            ratingEntity = ratingRepository.save(ratingEntity);
        }

        log.info("评分提交成功: ratingId={}", ratingEntity.getId());
        return convertToRatingDto(ratingEntity);
    }

    @Override
    @Transactional(readOnly = true)
    public RatingDto getUserRating(Long userId, Long podcastId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("用户不存在"));

        Podcast podcast = podcastRepository.findById(podcastId)
                .orElseThrow(() -> new RuntimeException("播客不存在"));

        return ratingRepository.findByUserAndPodcast(user, podcast)
                .map(this::convertToRatingDto)
                .orElse(null);
    }

    @Override
    @Transactional(readOnly = true)
    public Double getAverageRating(Long podcastId) {
        return ratingRepository.findAverageRatingByPodcastId(podcastId);
    }

    @Override
    @Transactional(readOnly = true)
    public Long getRatingCount(Long podcastId) {
        return ratingRepository.countByPodcastId(podcastId);
    }

    // 转换方法
    private SubscriptionDto convertToSubscriptionDto(Subscription subscription) {
        return SubscriptionDto.builder()
                .id(subscription.getId())
                .userId(subscription.getUser().getId())
                .podcast(podcastService.convertToDto(subscription.getPodcast(), subscription.getUser()))
                .isActive(subscription.getActive())
                .createdAt(subscription.getCreatedAt())
                .build();
    }

    private FavoriteDto convertToFavoriteDto(Favorite favorite) {
        return FavoriteDto.builder()
                .id(favorite.getId())
                .userId(favorite.getUser().getId())
                .episode(convertEpisodeToDto(favorite.getEpisode()))
                .createdAt(favorite.getCreatedAt())
                .build();
    }

    private EpisodeDto convertEpisodeToDto(Episode episode) {
        return EpisodeDto.builder()
                .id(episode.getId())
                .podcastId(episode.getPodcast().getId())
                .title(episode.getTitle())
                .description(episode.getDescription())
                .audioUrl(episode.getAudioUrl())
                .audioLength(episode.getAudioLength())
                .audioType(episode.getAudioType())
                .duration(episode.getDuration())
                .guid(episode.getGuid())
                .linkUrl(episode.getLinkUrl())
                .explicit(episode.getExplicit())
                .publishDate(episode.getPublishDate())
                .season(episode.getSeason())
                .episodeNumber(episode.getEpisodeNumber())
                .episodeType(episode.getEpisodeType())
                .createdAt(episode.getCreatedAt())
                .build();
    }

    private CommentDto convertToCommentDto(Comment comment) {
        return CommentDto.builder()
                .id(comment.getId())
                .userId(comment.getUser().getId())
                .user(convertUserToDto(comment.getUser()))
                .episodeId(comment.getEpisode().getId())
                .parentId(comment.getParent() != null ? comment.getParent().getId() : null)
                .content(comment.getContent())
                .isApproved(comment.getApproved())
                .likesCount(comment.getLikesCount())
                .createdAt(comment.getCreatedAt())
                .build();
    }

    private CommentDto convertToCommentDtoWithReplies(Comment comment) {
        CommentDto commentDto = convertToCommentDto(comment);

        // 获取回复评论
        List<Comment> replies = commentRepository.findByParentOrderByCreatedAtAsc(comment);
        List<CommentDto> replyDtos = replies.stream()
                .map(this::convertToCommentDto)
                .collect(Collectors.toList());

        commentDto.setReplies(replyDtos);
        return commentDto;
    }

    private UserDto convertUserToDto(User user) {
        return UserDto.builder()
                .id(user.getId())
                .username(user.getUsername())
                .email(user.getEmail())
                .avatarUrl(user.getAvatarUrl())
                .bio(user.getBio())
                .memberLevel(user.getMemberLevel())
                .emailVerified(user.getEmailVerified())
                .createdAt(user.getCreatedAt())
                .build();
    }

    private RatingDto convertToRatingDto(Rating rating) {
        return RatingDto.builder()
                .id(rating.getId())
                .userId(rating.getUser().getId())
                .podcastId(rating.getPodcast().getId())
                .rating(rating.getRating())
                .review(rating.getReview())
                .createdAt(rating.getCreatedAt())
                .build();
    }
}