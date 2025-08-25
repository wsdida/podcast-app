package com.podcast.controller;

import com.podcast.dto.*;
import com.podcast.model.User;
import com.podcast.security.CurrentUser;
import com.podcast.service.PodcastService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;

@Slf4j
@RestController
@RequestMapping("/podcasts")
@RequiredArgsConstructor
public class   PodcastController {

    private final PodcastService podcastService;

    @PostMapping("/subscribe")
    public ResponseEntity<PodcastDto> subscribeRss(
            @Valid @RequestBody RssSubscribeRequest request,
            @CurrentUser User user) {
        try {
            log.info("用户订阅RSS: userId={}, rssUrl={}", user.getId(), request.getRssUrl());
            PodcastDto podcast = podcastService.subscribeRss(request.getRssUrl(), user);
            return ResponseEntity.ok(podcast);
        } catch (Exception e) {
            log.error("RSS订阅失败: userId={}, error={}", user.getId(), e.getMessage());
            throw new RuntimeException(e.getMessage());
        }
    }

    @GetMapping
    public ResponseEntity<PaginationDto<PodcastDto>> getAllPodcasts(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir) {

        Sort sort = sortDir.equalsIgnoreCase("asc") ?
                Sort.by(sortBy).ascending() : Sort.by(sortBy).descending();
        Pageable pageable = PageRequest.of(page, size, sort);

        PaginationDto<PodcastDto> podcasts = podcastService.getAllPodcasts(pageable);
        return ResponseEntity.ok(podcasts);
    }

    @GetMapping("/{id}")
    public ResponseEntity<PodcastDto> getPodcast(
            @PathVariable Long id,
            @CurrentUser User user) {
        try {
            log.info("获取播客详情: podcastId={}, userId={}", id, user != null ? user.getId() : "anonymous");
            PodcastDto podcast = podcastService.getPodcast(id, user);
            return ResponseEntity.ok(podcast);
        } catch (Exception e) {
            log.error("获取播客详情失败: id={}, error={}", id, e.getMessage());
            throw new RuntimeException("获取播客详情失败: " + e.getMessage());
        }
    }

    @GetMapping("/{id}/episodes")
    public ResponseEntity<PaginationDto<EpisodeDto>> getEpisodes(
            @PathVariable Long id,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "publishDate") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir,
            @CurrentUser User user) {

        Sort sort = sortDir.equalsIgnoreCase("asc") ?
                Sort.by(sortBy).ascending() : Sort.by(sortBy).descending();
        Pageable pageable = PageRequest.of(page, size, sort);

        PaginationDto<EpisodeDto> episodes = podcastService.getEpisodes(id, pageable, user);
        return ResponseEntity.ok(episodes);
    }

    @DeleteMapping("/{id}/unsubscribe")
    public ResponseEntity<?> unsubscribePodcast(
            @PathVariable Long id,
            @CurrentUser User user) {
        try {
            podcastService.unsubscribePodcast(id, user);
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            throw new RuntimeException(e.getMessage());
        }
    }

    @GetMapping("/{id}/stats")
    public ResponseEntity<?> getPodcastStats(@PathVariable Long id) {
        // 统计信息可以通过getPodcast方法获取
        return ResponseEntity.ok().build();
    }
// backend/src/main/java/com/podcast/controller/PodcastController.java
// 添加订阅接口

    @PostMapping("/{id}/subscribe")
    public ResponseEntity<PodcastDto> subscribePodcast(
            @PathVariable Long id,
            @CurrentUser User user) {
        try {
            log.info("用户订阅播客: userId={}, podcastId={}", user.getId(), id);
            PodcastDto podcast = podcastService.subscribePodcast(id, user);
            return ResponseEntity.ok(podcast);
        } catch (Exception e) {
            log.error("订阅失败: userId={}, podcastId={}, error={}", user.getId(), id, e.getMessage());
            throw new RuntimeException(e.getMessage());
        }
    }
    @GetMapping("/search")
    public ResponseEntity<PaginationDto<PodcastDto>> searchPodcasts(
            @RequestParam String q,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {

        Pageable pageable = PageRequest.of(page, size);
        PaginationDto<PodcastDto> podcasts = podcastService.searchPodcasts(q, pageable);
        return ResponseEntity.ok(podcasts);
    }

    @GetMapping("/latest")
    public ResponseEntity<PaginationDto<PodcastDto>> getLatestPodcasts(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {

        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        PaginationDto<PodcastDto> podcasts = podcastService.getLatestPodcasts(pageable);
        return ResponseEntity.ok(podcasts);
    }

    @GetMapping("/recommendations")
    public ResponseEntity<PaginationDto<PodcastDto>> getRecommendations(
            @CurrentUser User user,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        try {
            log.info("获取推荐播客: userId={}", user != null ? user.getId() : "anonymous");

            Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
            PaginationDto<PodcastDto> recommendations;

            if (user != null) {
                // 登录用户：基于订阅历史推荐
                recommendations = podcastService.getRecommendedPodcastsForUser(user, pageable);
            } else {
                // 未登录用户：推荐热门播客
                recommendations = podcastService.getPopularPodcasts(pageable);
            }

            return ResponseEntity.ok(recommendations);
        } catch (Exception e) {
            log.error("获取推荐播客失败: {}", e.getMessage());
            throw new RuntimeException("获取推荐播客失败");
        }
    }
}