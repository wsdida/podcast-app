// backend/src/main/java/com/podcast/controller/InteractionController.java
package com.podcast.controller;

import com.podcast.dto.*;
import com.podcast.model.User;
import com.podcast.security.CurrentUser;
import com.podcast.service.InteractionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/interactions")
@RequiredArgsConstructor
public class InteractionController {

    private final InteractionService interactionService;


    // 订阅相关接口
    @PostMapping("/subscriptions")
    public ResponseEntity<SubscriptionDto> subscribePodcast(
            @RequestBody Map<String, Long> request,
            @CurrentUser User user) {
        try {
            Long podcastId = request.get("podcastId");
            log.info("用户订阅播客: userId={}, podcastId={}", user.getId(), podcastId);

            SubscriptionDto subscription = interactionService
                    .subscribePodcast(user.getId(), podcastId);
            return ResponseEntity.ok(subscription);
        } catch (Exception e) {
            log.error("订阅播客失败: {}", e.getMessage());
            throw new RuntimeException("订阅播客失败: " + e.getMessage());
        }
    }

    @DeleteMapping("/subscriptions/{podcastId}")
    public ResponseEntity<Map<String, String>> unsubscribePodcast(
            @PathVariable Long podcastId,
            @CurrentUser User user) {
        try {
            log.info("用户取消订阅播客: userId={}, podcastId={}", user.getId(), podcastId);
            interactionService.unsubscribePodcast(user.getId(), podcastId);

            Map<String, String> response = new HashMap<>();
            response.put("message", "取消订阅成功");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("取消订阅播客失败: {}", e.getMessage());
            throw new RuntimeException("取消订阅播客失败: " + e.getMessage());
        }
    }

    @GetMapping("/subscriptions")
    public ResponseEntity<PaginationDto<SubscriptionDto>> getUserSubscriptions(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @CurrentUser User user) {
        try {
            log.info("获取用户订阅列表: userId={}, page={}, size={}", user.getId(), page, size);

            Pageable pageable = PageRequest.of(page, size);
            PaginationDto<SubscriptionDto> subscriptions = interactionService
                    .getUserSubscriptions(user.getId(), pageable);
            return ResponseEntity.ok(subscriptions);
        } catch (Exception e) {
            log.error("获取订阅列表失败: {}", e.getMessage());
            throw new RuntimeException("获取订阅列表失败: " + e.getMessage());
        }
    }

    // 收藏相关接口
    @PostMapping("/favorites")
    public ResponseEntity<FavoriteDto> addFavorite(
            @RequestBody Map<String, Long> request,
            @CurrentUser User user) {
        try {
            Long episodeId = request.get("episodeId");
            log.info("用户收藏单集: userId={}, episodeId={}", user.getId(), episodeId);

            FavoriteDto favorite = interactionService.addFavorite(user.getId(), episodeId);
            return ResponseEntity.ok(favorite);
        } catch (Exception e) {
            log.error("收藏单集失败: {}", e.getMessage());
            throw new RuntimeException("收藏单集失败: " + e.getMessage());
        }
    }

    @DeleteMapping("/favorites/{episodeId}")
    public ResponseEntity<Map<String, String>> removeFavorite(
            @PathVariable Long episodeId,
            @CurrentUser User user) {
        try {
            log.info("用户取消收藏单集: userId={}, episodeId={}", user.getId(), episodeId);
            interactionService.removeFavorite(user.getId(), episodeId);

            Map<String, String> response = new HashMap<>();
            response.put("message", "取消收藏成功");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("取消收藏单集失败: {}", e.getMessage());
            throw new RuntimeException("取消收藏单集失败: " + e.getMessage());
        }
    }

    @GetMapping("/favorites")
    public ResponseEntity<PaginationDto<FavoriteDto>> getUserFavorites(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @CurrentUser User user) {
        try {
            log.info("获取用户收藏列表: userId={}, page={}, size={}", user.getId(), page, size);

            Pageable pageable = PageRequest.of(page, size);
            PaginationDto<FavoriteDto> favorites = interactionService
                    .getUserFavorites(user.getId(), pageable);
            return ResponseEntity.ok(favorites);
        } catch (Exception e) {
            log.error("获取收藏列表失败: {}", e.getMessage());
            throw new RuntimeException("获取收藏列表失败: " + e.getMessage());
        }
    }

    // 评论相关接口
    @PostMapping("/comments")
    public ResponseEntity<CommentDto> postComment(
            @RequestBody Map<String, Object> request,
            @CurrentUser User user) {
        try {
            Long episodeId = ((Number) request.get("episodeId")).longValue();
            String content = (String) request.get("content");
            Long parentId = request.get("parentId") != null
                    ? ((Number) request.get("parentId")).longValue() : null;

            log.info("用户发表评论: userId={}, episodeId={}, parentId={}",
                    user.getId(), episodeId, parentId);

            CommentDto comment = interactionService.postComment(
                    user.getId(), episodeId, parentId, content);
            return ResponseEntity.ok(comment);
        } catch (Exception e) {
            log.error("发表评论失败: {}", e.getMessage());
            throw new RuntimeException("发表评论失败: " + e.getMessage());
        }
    }

    @GetMapping("/comments")
    public ResponseEntity<PaginationDto<CommentDto>> getEpisodeComments(
            @RequestParam Long episodeId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        try {
            log.info("获取单集评论: episodeId={}, page={}, size={}", episodeId, page, size);

            Pageable pageable = PageRequest.of(page, size);
            PaginationDto<CommentDto> comments = interactionService
                    .getEpisodeComments(episodeId, pageable);
            return ResponseEntity.ok(comments);
        } catch (Exception e) {
            log.error("获取评论失败: {}", e.getMessage());
            throw new RuntimeException("获取评论失败: " + e.getMessage());
        }
    }

    @DeleteMapping("/comments/{id}")
    public ResponseEntity<Map<String, String>> deleteComment(
            @PathVariable Long id,
            @CurrentUser User user) {
        try {
            log.info("用户删除评论: userId={}, commentId={}", user.getId(), id);
            interactionService.deleteComment(user.getId(), id);

            Map<String, String> response = new HashMap<>();
            response.put("message", "评论删除成功");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("删除评论失败: {}", e.getMessage());
            throw new RuntimeException("删除评论失败: " + e.getMessage());
        }
    }

    @PostMapping("/comments/{id}/like")
    public ResponseEntity<CommentDto> likeComment(
            @PathVariable Long id,
            @CurrentUser User user) {
        try {
            log.info("用户点赞评论: userId={}, commentId={}", user.getId(), id);
            CommentDto comment = interactionService.likeComment(user.getId(), id);
            return ResponseEntity.ok(comment);
        } catch (Exception e) {
            log.error("点赞评论失败: {}", e.getMessage());
            throw new RuntimeException("点赞评论失败: " + e.getMessage());
        }
    }

    // 评分相关接口
    @PostMapping("/ratings")
    public ResponseEntity<RatingDto> submitRating(
            @RequestBody Map<String, Object> request,
            @CurrentUser User user) {
        try {
            Long podcastId = ((Number) request.get("podcastId")).longValue();
            Integer rating = ((Number) request.get("rating")).intValue();
            String review = (String) request.get("review");

            log.info("用户提交评分: userId={}, podcastId={}, rating={}",
                    user.getId(), podcastId, rating);

            RatingDto ratingDto = interactionService.submitRating(
                    user.getId(), podcastId, rating, review);
            return ResponseEntity.ok(ratingDto);
        } catch (Exception e) {
            log.error("提交评分失败: {}", e.getMessage());
            throw new RuntimeException("提交评分失败: " + e.getMessage());
        }
    }

    @GetMapping("/ratings/{podcastId}")
    public ResponseEntity<Map<String, Object>> getPodcastRating(
            @PathVariable Long podcastId,
            @CurrentUser User user) {
        try {
            log.info("获取播客评分: podcastId={}", podcastId);

            Double averageRating = interactionService.getAverageRating(podcastId);
            Long ratingCount = interactionService.getRatingCount(podcastId);
            RatingDto userRating = user != null
                    ? interactionService.getUserRating(user.getId(), podcastId)
                    : null;

            Map<String, Object> response = new HashMap<>();
            response.put("averageRating", averageRating);
            response.put("ratingCount", ratingCount);
            response.put("userRating", userRating);

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("获取播客评分失败: {}", e.getMessage());
            throw new RuntimeException("获取播客评分失败: " + e.getMessage());
        }
    }
}