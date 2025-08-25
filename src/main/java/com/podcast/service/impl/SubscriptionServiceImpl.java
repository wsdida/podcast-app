// backend/src/main/java/com/podcast/service/impl/SubscriptionServiceImpl.java
package com.podcast.service.impl;

import com.podcast.dto.CategoryDto;
import com.podcast.dto.PodcastDto;
import com.podcast.model.Category;
import com.podcast.model.Podcast;
import com.podcast.model.Subscription;
import com.podcast.model.User;
import com.podcast.repository.CategoryRepository;
import com.podcast.repository.PodcastRepository;
import com.podcast.repository.SubscriptionRepository;
import com.podcast.service.SubscriptionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class SubscriptionServiceImpl implements SubscriptionService {

    private final SubscriptionRepository subscriptionRepository;
    private final PodcastRepository podcastRepository;
    private final CategoryRepository categoryRepository; // 用于转换DTO

    @Override

    public PodcastDto subscribePodcast(Long podcastId, User user) {
        // 检查播客是否存在
        Podcast podcast = podcastRepository.findById(podcastId)
                .orElseThrow(() -> new RuntimeException("播客不存在"));

        // 检查是否已经订阅
        boolean alreadySubscribed = subscriptionRepository
                .existsByUserAndPodcastAndActiveTrue(user, podcast);

        if (alreadySubscribed) {
            log.info("用户已订阅该播客: userId={}, podcastId={}", user.getId(), podcastId);
            return convertToDto(podcast, user);
        }

        // 创建订阅
        Subscription subscription = Subscription.builder()
                .user(user)
                .podcast(podcast)
                .active(true)
                .build();

        subscriptionRepository.save(subscription);
        log.info("用户订阅播客成功: userId={}, podcastId={}", user.getId(), podcastId);

        return convertToDto(podcast, user);
    }
    private PodcastDto convertToDto(Podcast podcast, User user) {
        Long subscriberCount = podcastRepository.countSubscribersByPodcastId(podcast.getId());
        Long episodeCount = podcastRepository.countEpisodesByPodcastId(podcast.getId());
        Boolean isSubscribed = false;

        if (user != null) {
            isSubscribed = isSubscribed(podcast.getId(), user);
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
    @Override
    public void unsubscribePodcast(Long podcastId, User user) {
        // 检查播客是否存在
        Podcast podcast = podcastRepository.findById(podcastId)
                .orElseThrow(() -> new RuntimeException("播客不存在"));

        // 查找订阅记录
        Subscription subscription = subscriptionRepository
                .findByUserAndPodcast(user, podcast)
                .orElseThrow(() -> new RuntimeException("未订阅该播客"));

        // 取消订阅
        subscription.setActive(false);
        subscriptionRepository.save(subscription);

        log.info("用户取消订阅播客: userId={}, podcastId={}", user.getId(), podcastId);
    }

    @Override
    public boolean isSubscribed(Long podcastId, User user) {
        return subscriptionRepository.existsByUserAndPodcastAndActiveTrue(user,
                podcastRepository.findById(podcastId).orElse(null));
    }
}