package com.podcast.service.impl;

import com.podcast.aspect.Cacheable;
import com.podcast.dto.*;
import com.podcast.model.*;
import com.podcast.repository.*;
import com.podcast.service.PodcastService;
import com.podcast.service.SubscriptionService;
import com.podcast.util.RssParser;
import com.rometools.rome.feed.synd.SyndFeed;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class PodcastServiceImpl implements PodcastService {

    private final PodcastRepository podcastRepository;
    private final EpisodeRepository episodeRepository;
    private final CategoryRepository categoryRepository;
    private final SubscriptionRepository subscriptionRepository;
    private final RssParser rssParser;
    private final SubscriptionService subscriptionService;

    @Override
    @Transactional(readOnly = true)
    @Cacheable
    public PaginationDto<PodcastDto> getRecommendedPodcastsForUser(User user, Pageable pageable) {
        log.info("为用户生成推荐: userId={}", user.getId());

        try {
            // 1. 获取用户订阅的播客ID
            List<Long> subscribedPodcastIds = subscriptionRepository
                    .findSubscribedPodcastIdsByUserId(user.getId());

            if (subscribedPodcastIds.isEmpty()) {
                // 如果用户没有订阅，返回热门播客
                return getPopularPodcasts(pageable);
            }

            // 2. 获取用户订阅播客的分类
            List<Category> userCategories = podcastRepository
                    .findAllById(subscribedPodcastIds).stream()
                    .map(Podcast::getCategory)
                    .filter(Objects::nonNull)
                    .distinct()
                    .collect(Collectors.toList());

            List<Long> categoryIds = userCategories.stream()
                    .map(Category::getId)
                    .collect(Collectors.toList());

            // 3. 推荐同分类但未订阅的播客
            Page<Podcast> recommendedPodcasts;
            if (!categoryIds.isEmpty()) {
                recommendedPodcasts = podcastRepository
                        .findRecommendedPodcasts(user.getId(), categoryIds, pageable);
            } else {
                // 如果没有分类信息，推荐最新的播客
                recommendedPodcasts = podcastRepository
                        .findLatestPodcasts(pageable);
            }

            List<PodcastDto> podcastDtos = recommendedPodcasts.getContent().stream()
                    .map(podcast -> convertToDto(podcast, user))
                    .collect(Collectors.toList());

            return PaginationDto.<PodcastDto>builder()
                    .content(podcastDtos)
                    .page(recommendedPodcasts.getNumber())
                    .size(recommendedPodcasts.getSize())
                    .totalElements(recommendedPodcasts.getTotalElements())
                    .totalPages(recommendedPodcasts.getTotalPages())
                    .first(recommendedPodcasts.isFirst())
                    .last(recommendedPodcasts.isLast())
                    .build();

        } catch (Exception e) {
            log.error("生成用户推荐失败: userId={}, error={}", user.getId(), e.getMessage());
            // 出错时返回热门播客
            return getPopularPodcasts(pageable);
        }
    }
    @Override
    @Transactional(readOnly = true)
    @Cacheable
    public PaginationDto<PodcastDto> getPopularPodcasts(Pageable pageable) {
        log.info("获取热门播客");

        // 按订阅数排序获取热门播客
        Page<Podcast> popularPodcasts = podcastRepository
                .findPopularPodcasts(pageable);

        List<PodcastDto> podcastDtos = popularPodcasts.getContent().stream()
                .map(podcast -> convertToDto(podcast, null))
                .collect(Collectors.toList());

        return PaginationDto.<PodcastDto>builder()
                .content(podcastDtos)
                .page(popularPodcasts.getNumber())
                .size(popularPodcasts.getSize())
                .totalElements(popularPodcasts.getTotalElements())
                .totalPages(popularPodcasts.getTotalPages())
                .first(popularPodcasts.isFirst())
                .last(popularPodcasts.isLast())
                .build();
    }

    @Override
    public PodcastDto subscribePodcast(Long podcastId, User user) {
        return subscriptionService.subscribePodcast(podcastId, user);
    }
// backend/src/main/java/com/podcast/service/impl/PodcastServiceImpl.java
// 添加实现方法

    @Override
    @Transactional(readOnly = true)
    @Cacheable
    public PaginationDto<PodcastDto> getPodcastsByCategory(Long categoryId, Pageable pageable, User user) {
        log.info("获取分类下播客: categoryId={}", categoryId);

        Page<Podcast> podcastPage = podcastRepository.findByCategoryIdAndActiveTrue(categoryId, pageable);

        List<PodcastDto> podcastDtos = podcastPage.getContent().stream()
                .map(podcast -> convertToDto(podcast, user))
                .collect(Collectors.toList());

        return PaginationDto.<PodcastDto>builder()
                .content(podcastDtos)
                .page(podcastPage.getNumber())
                .size(podcastPage.getSize())
                .totalElements(podcastPage.getTotalElements())
                .totalPages(podcastPage.getTotalPages())
                .first(podcastPage.isFirst())
                .last(podcastPage.isLast())
                .build();
    }
    @Override
    public PodcastDto subscribeRss(String rssUrl, User user) {
        log.info("开始订阅RSS: {}", rssUrl);

        // 检查是否已存在
        if (podcastRepository.existsByRssUrl(rssUrl)) {
            Podcast existingPodcast = podcastRepository.findByRssUrl(rssUrl)
                    .orElseThrow(() -> new RuntimeException("播客不存在"));
            return convertToDto(existingPodcast, user);
        }

        try {
            // 解析RSS
            SyndFeed feed = rssParser.parseRss(rssUrl);

            // 提取播客信息
            Podcast podcast = rssParser.extractPodcastInfo(feed, rssUrl);

            // 保存到数据库
            Podcast savedPodcast = podcastRepository.save(podcast);

            // 解析并保存单集
            List<Episode> episodes = rssParser.extractEpisodes(feed, savedPodcast);
            episodeRepository.saveAll(episodes);

            log.info("RSS订阅成功: id={}, title={}", savedPodcast.getId(), savedPodcast.getTitle());

            // 触发首次同步
            syncPodcast(savedPodcast.getId());

            return convertToDto(savedPodcast, user);
        } catch (Exception e) {
            log.error("RSS订阅失败: url={}, error={}", rssUrl, e.getMessage());
            throw new RuntimeException("RSS订阅失败: " + e.getMessage());
        }
    }

// backend/src/main/java/com/podcast/service/impl/PodcastServiceImpl.java
// 在 syncPodcast 方法中替换原来的 SyncResult 构造方式

    @Override
    public SyncResult syncPodcast(Long podcastId) {
        log.info("开始同步播客: id={}", podcastId);

        Podcast podcast = podcastRepository.findById(podcastId)
                .orElseThrow(() -> new RuntimeException("播客不存在"));

        try {
            // 获取RSS内容
            SyndFeed feed = rssParser.parseRss(podcast.getRssUrl());

            // 解析单集信息
            List<Episode> newEpisodes = rssParser.extractEpisodes(feed, podcast);

            // 检查新单集
            int newEpisodeCount = 0;
            int updatedEpisodeCount = 0;

            for (Episode episode : newEpisodes) {
                if (!episodeRepository.existsByGuid(episode.getGuid())) {
                    episodeRepository.save(episode);
                    newEpisodeCount++;
                } else {
                    // 更新现有单集信息（如果需要）
                    Optional<Episode> existingEpisode = episodeRepository.findByGuid(episode.getGuid());
                    if (existingEpisode.isPresent()) {
                        Episode existing = existingEpisode.get();
                        // 检查是否有更新
                        if (!existing.getTitle().equals(episode.getTitle()) ||
                                !existing.getDescription().equals(episode.getDescription())) {
                            existing.setTitle(episode.getTitle());
                            existing.setDescription(episode.getDescription());
                            existing.setPublishDate(episode.getPublishDate());
                            episodeRepository.save(existing);
                            updatedEpisodeCount++;
                        }
                    }
                }
            }

            // 更新播客信息
            Podcast updatedPodcast = rssParser.extractPodcastInfo(feed, podcast.getRssUrl());
            podcast.setTitle(updatedPodcast.getTitle());
            podcast.setDescription(updatedPodcast.getDescription());
            podcast.setImageUrl(updatedPodcast.getImageUrl());
            podcast.setLastSync(LocalDateTime.now());
            podcast.setNextSync(LocalDateTime.now().plusHours(1)); // 1小时后再次同步
            podcastRepository.save(podcast);

            log.info("播客同步完成: id={}, 新增单集={}, 更新单集={}",
                    podcastId, newEpisodeCount, updatedEpisodeCount);

            return SyncResult.success(
                    podcastId,
                    podcast.getTitle(),
                    newEpisodeCount,
                    updatedEpisodeCount
            );

        } catch (Exception e) {
            log.error("播客同步失败: id={}, error={}", podcastId, e.getMessage());
            return SyncResult.failure("同步失败: " + e.getMessage());
        }
    }

    @Override
    @Transactional(readOnly = true)
    @Cacheable
    public PodcastDto getPodcast(Long id, User user) {
        Podcast podcast = podcastRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("播客不存在"));

        return convertToDto(podcast, user);
    }

    @Override
    @Transactional(readOnly = true)
    public PaginationDto<EpisodeDto> getEpisodes(Long podcastId, Pageable pageable, User user) {
        Podcast podcast = podcastRepository.findById(podcastId)
                .orElseThrow(() -> new RuntimeException("播客不存在"));

        Page<Episode> episodePage = episodeRepository.findByPodcastIdOrderByPublishDateDesc(
                podcastId, pageable);

        List<EpisodeDto> episodeDtos = episodePage.getContent().stream()
                .map(episode -> convertEpisodeToDto(episode, user))
                .collect(Collectors.toList());

        return PaginationDto.<EpisodeDto>builder()
                .content(episodeDtos)
                .page(episodePage.getNumber())
                .size(episodePage.getSize())
                .totalElements(episodePage.getTotalElements())
                .totalPages(episodePage.getTotalPages())
                .first(episodePage.isFirst())
                .last(episodePage.isLast())
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    @Cacheable
    public PaginationDto<PodcastDto> getAllPodcasts(Pageable pageable) {
        Page<Podcast> podcastPage = podcastRepository.findAllActive(pageable);

        List<PodcastDto> podcastDtos = podcastPage.getContent().stream()
                .map(podcast -> convertToDto(podcast, null))
                .collect(Collectors.toList());

        return PaginationDto.<PodcastDto>builder()
                .content(podcastDtos)
                .page(podcastPage.getNumber())
                .size(podcastPage.getSize())
                .totalElements(podcastPage.getTotalElements())
                .totalPages(podcastPage.getTotalPages())
                .first(podcastPage.isFirst())
                .last(podcastPage.isLast())
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    @Cacheable
    public PaginationDto<PodcastDto> getPodcastsByCategory(Long categoryId, Pageable pageable) {
        Page<Podcast> podcastPage = podcastRepository.findByCategoryId(categoryId, pageable);

        List<PodcastDto> podcastDtos = podcastPage.getContent().stream()
                .map(podcast -> convertToDto(podcast, null))
                .collect(Collectors.toList());

        return PaginationDto.<PodcastDto>builder()
                .content(podcastDtos)
                .page(podcastPage.getNumber())
                .size(podcastPage.getSize())
                .totalElements(podcastPage.getTotalElements())
                .totalPages(podcastPage.getTotalPages())
                .first(podcastPage.isFirst())
                .last(podcastPage.isLast())
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    @Cacheable
    public List<CategoryDto> getAllCategories() {
        List<Category> categories = categoryRepository.findByActiveTrueOrderBySortOrder();
        
        // 批量获取所有分类的播客数量，避免N+1查询问题
        List<Long> categoryIds = categories.stream()
                .map(Category::getId)
                .collect(Collectors.toList());
        
        Map<Long, Long> podcastCountMap;
        if (!categoryIds.isEmpty()) {
            List<Object[]> podcastCounts = categoryRepository.countPodcastsByCategoryIds(categoryIds);
            podcastCountMap = podcastCounts.stream()
                    .collect(Collectors.toMap(
                            result -> (Long) result[0],  // category id
                            result -> (Long) result[1]   // podcast count
                    ));
        } else {
            podcastCountMap = new HashMap<>();
        }

        return categories.stream()
                .map(category -> convertCategoryToDtoWithCount(category, podcastCountMap.getOrDefault(category.getId(), 0L)))
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public CategoryDto getCategory(Long id) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("分类不存在"));

        return convertCategoryToDto(category);
    }

    @Override
    public void unsubscribePodcast(Long podcastId, User user) {
        subscriptionService.unsubscribePodcast(podcastId, user);
    }

    @Override
    @Transactional(readOnly = true)
    @Cacheable
    public PaginationDto<PodcastDto> searchPodcasts(String keyword, Pageable pageable) {
        Page<Podcast> podcastPage = podcastRepository.findByTitleContainingIgnoreCase(
                keyword, pageable);

        List<PodcastDto> podcastDtos = podcastPage.getContent().stream()
                .map(podcast -> convertToDto(podcast, null))
                .collect(Collectors.toList());

        return PaginationDto.<PodcastDto>builder()
                .content(podcastDtos)
                .page(podcastPage.getNumber())
                .size(podcastPage.getSize())
                .totalElements(podcastPage.getTotalElements())
                .totalPages(podcastPage.getTotalPages())
                .first(podcastPage.isFirst())
                .last(podcastPage.isLast())
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    @Cacheable
    public PaginationDto<PodcastDto> getLatestPodcasts(Pageable pageable) {
        Page<Podcast> podcastPage = podcastRepository.findLatestPodcasts(pageable);

        List<PodcastDto> podcastDtos = podcastPage.getContent().stream()
                .map(podcast -> convertToDto(podcast, null))
                .collect(Collectors.toList());

        return PaginationDto.<PodcastDto>builder()
                .content(podcastDtos)
                .page(podcastPage.getNumber())
                .size(podcastPage.getSize())
                .totalElements(podcastPage.getTotalElements())
                .totalPages(podcastPage.getTotalPages())
                .first(podcastPage.isFirst())
                .last(podcastPage.isLast())
                .build();
    }

    public PodcastDto convertToDto(Podcast podcast, User user) {
        Long subscriberCount = podcastRepository.countSubscribersByPodcastId(podcast.getId());
        Long episodeCount = podcastRepository.countEpisodesByPodcastId(podcast.getId());
        Boolean isSubscribed = false;

        if (user != null) {
            isSubscribed = subscriptionService.isSubscribed(podcast.getId(), user);
        }

        CategoryDto categoryDto = null;
        if (podcast.getCategory() != null) {
            categoryDto = convertCategoryToDto(podcast.getCategory());
        }

        return PodcastDto.builder()
                .id(podcast.getId())
                .title(podcast.getTitle())
                .description(podcast.getDescription())
                .author(podcast.getAuthor())
                .imageUrl(podcast.getImageUrl())
                .rssUrl(podcast.getRssUrl())
                .websiteUrl(podcast.getWebsiteUrl())
                .language(podcast.getLanguage())
                .explicit(podcast.getExplicit())
                .category(categoryDto)
                .subscriberCount(subscriberCount)
                .episodeCount(episodeCount)
                .isSubscribed(isSubscribed)
                .lastSync(podcast.getLastSync())
                .createdAt(podcast.getCreatedAt())
                .build();
    }

    public EpisodeDto convertEpisodeToDto(Episode episode, User user) {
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
                .imageUrl(episode.getPodcast().getImageUrl()) // 从播客获取图片
                .podcastTitle(episode.getPodcast().getTitle()) // 添加播客标题
                .createdAt(episode.getCreatedAt())
                .build();
    }

    private CategoryDto convertCategoryToDto(Category category) {
        Long podcastCount = categoryRepository.countPodcastsByCategoryId(category.getId());

        return CategoryDto.builder()
                .id(category.getId())
                .name(category.getName())
                .slug(category.getSlug())
                .description(category.getDescription())
                .iconUrl(category.getIconUrl())
                .parentId(category.getParentId())
                .sortOrder(category.getSortOrder())
                .isActive(category.getActive())
                .podcastCount(podcastCount)
                .createdAt(category.getCreatedAt())
                .build();
    }

    // 添加批量处理用的转换方法
    private CategoryDto convertCategoryToDtoWithCount(Category category, Long podcastCount) {
        return CategoryDto.builder()
                .id(category.getId())
                .name(category.getName())
                .slug(category.getSlug())
                .description(category.getDescription())
                .iconUrl(category.getIconUrl())
                .parentId(category.getParentId())
                .sortOrder(category.getSortOrder())
                .isActive(category.getActive())
                .podcastCount(podcastCount)
                .createdAt(category.getCreatedAt())
                .build();
    }

}