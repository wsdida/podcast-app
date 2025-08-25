// backend/src/main/java/com/podcast/service/impl/SearchServiceImpl.java
package com.podcast.service.impl;

import com.podcast.aspect.Cacheable;
import com.podcast.dto.*;
import com.podcast.model.Podcast;
import com.podcast.model.SearchHistory;
import com.podcast.model.User;
import com.podcast.repository.*;
import com.podcast.service.SearchService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class SearchServiceImpl implements SearchService {

    private final SearchHistoryRepository searchHistoryRepository;
    private final PodcastRepository podcastRepository;
    private final EpisodeRepository episodeRepository;
    private final CategoryRepository categoryRepository;
    private final UserRepository userRepository;

    @Override
    @Transactional
    @Cacheable
    public <T> SearchResult<T> search(String keyword, String type, Long categoryId, Pageable pageable, User user) {
        log.info("执行搜索: keyword={}, type={}, categoryId={}, userId={}",
                keyword, type, categoryId, user != null ? user.getId() : "anonymous");

        if (!StringUtils.hasText(keyword)) {
            return SearchResult.<T>builder()
                    .results(Collections.emptyList())
                    .totalElements(0)
                    .totalPages(0)
                    .currentPage(pageable.getPageNumber())
                    .pageSize(pageable.getPageSize())
                    .first(true)
                    .last(true)
                    .build();
        }

        // 记录搜索历史
        if (user != null) {
            recordSearch(keyword, user);
        }

        List<T> results = new ArrayList<>();
        long totalElements = 0;

        switch (type.toLowerCase()) {
            case "podcast":
                Page<PodcastDto> podcastResults = searchPodcasts(keyword, categoryId, pageable);
                results = (List<T>) podcastResults.getContent();
                totalElements = podcastResults.getTotalElements();
                break;
            case "episode":
                Page<EpisodeDto> episodeResults = searchEpisodes(keyword, categoryId, pageable);
                results = (List<T>) episodeResults.getContent();
                totalElements = episodeResults.getTotalElements();
                break;
            case "all":
            default:
                // 综合搜索，优先显示播客
                Page<PodcastDto> allPodcastResults = searchPodcasts(keyword, categoryId, pageable);
                results = (List<T>) allPodcastResults.getContent();
                totalElements = allPodcastResults.getTotalElements();
                break;
        }

        int totalPages = (int) Math.ceil((double) totalElements / pageable.getPageSize());

        return SearchResult.<T>builder()
                .results(results)
                .totalElements(totalElements)
                .totalPages(totalPages)
                .currentPage(pageable.getPageNumber())
                .pageSize(pageable.getPageSize())
                .first(pageable.getPageNumber() == 0)
                .last(pageable.getPageNumber() >= totalPages - 1)
                .facets(buildSearchFacets(keyword))
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public List<String> getSuggestions(String keyword, User user) {
        log.info("获取搜索建议: keyword={}, userId={}", keyword, user != null ? user.getId() : "anonymous");

        List<String> suggestions = new ArrayList<>();

        if (!StringUtils.hasText(keyword)) {
            // 返回热门搜索词
            List<TrendingSearchDto> trending = getTrendingSearches(10);
            suggestions.addAll(trending.stream()
                    .map(TrendingSearchDto::getKeyword)
                    .collect(Collectors.toList()));
            return suggestions;
        }

        // 从搜索历史获取建议
        if (user != null) {
            Page<SearchHistory> userHistory = searchHistoryRepository
                    .findByUserIdAndKeywordContaining(user.getId(), keyword, Pageable.ofSize(5));
            suggestions.addAll(userHistory.getContent().stream()
                    .map(SearchHistory::getKeyword)
                    .collect(Collectors.toList()));
        }

        // 从热门搜索获取建议
        if (suggestions.size() < 10) {
            List<TrendingSearchDto> trending = getTrendingSearches(10);
            suggestions.addAll(trending.stream()
                    .map(TrendingSearchDto::getKeyword)
                    .filter(k -> k.contains(keyword) && !suggestions.contains(k))
                    .limit(10 - suggestions.size())
                    .collect(Collectors.toList()));
        }

        // 从播客标题获取建议
        if (suggestions.size() < 10) {
            List<String> podcastTitles = podcastRepository
                    .findTop10ByTitleContainingIgnoreCase(keyword);
            suggestions.addAll(podcastTitles);
        }

        return suggestions.stream().distinct().limit(10).collect(Collectors.toList());
    }

    @Override
    public void recordSearch(String keyword, User user) {
        if (!StringUtils.hasText(keyword)) {
            return;
        }

        try {
            SearchHistory history;
            Optional<SearchHistory> existingHistory;

            if (user != null) {
                existingHistory = searchHistoryRepository.findByUserIdAndKeyword(user.getId(), keyword);
            } else {
                existingHistory = Optional.empty();
            }

            if (existingHistory.isPresent()) {
                history = existingHistory.get();
                history.setSearchCount(history.getSearchCount() + 1);
                history.setLastSearched(LocalDateTime.now());
            } else {
                history = SearchHistory.builder()
                        .user(user)
                        .keyword(keyword)
                        .searchCount(1)
                        .lastSearched(LocalDateTime.now())
                        .build();
            }

            searchHistoryRepository.save(history);
            log.info("搜索记录已保存: keyword={}, userId={}", keyword, user != null ? user.getId() : "anonymous");
        } catch (Exception e) {
            log.error("记录搜索失败: keyword={}, error={}", keyword, e.getMessage());
        }
    }

    @Override
    @Transactional(readOnly = true)
    public List<TrendingSearchDto> getTrendingSearches(int limit) {
        log.info("获取热门搜索: limit={}", limit);

        List<Object[]> trendingData = searchHistoryRepository.findTrendingSearches();
        List<TrendingSearchDto> trendingSearches = new ArrayList<>();

        for (int i = 0; i < Math.min(trendingData.size(), limit); i++) {
            Object[] data = trendingData.get(i);
            trendingSearches.add(TrendingSearchDto.builder()
                    .keyword((String) data[0])
                    .searchCount(((Number) data[1]).longValue())
                    .rank(i + 1)
                    .build());
        }

        return trendingSearches;
    }

    @Override
    @Transactional(readOnly = true)
    public PaginationDto<SearchHistoryDto> getSearchHistory(User user, Pageable pageable) {
        log.info("获取搜索历史: userId={}", user != null ? user.getId() : "anonymous");

        Page<SearchHistory> historyPage;
        if (user != null) {
            historyPage = searchHistoryRepository
                    .findByUserIdOrderByLastSearchedDesc(user.getId(), pageable);
        } else {
            historyPage = searchHistoryRepository
                    .findByUserIsNullOrderByLastSearchedDesc(pageable);
        }

        List<SearchHistoryDto> historyDtos = historyPage.getContent().stream()
                .map(this::convertToHistoryDto)
                .collect(Collectors.toList());

        return PaginationDto.<SearchHistoryDto>builder()
                .content(historyDtos)
                .page(historyPage.getNumber())
                .size(historyPage.getSize())
                .totalElements(historyPage.getTotalElements())
                .totalPages(historyPage.getTotalPages())
                .first(historyPage.isFirst())
                .last(historyPage.isLast())
                .build();
    }

    @Override
    public void clearSearchHistory(User user) {
        log.info("清空搜索历史: userId={}", user != null ? user.getId() : "anonymous");

        if (user != null) {
            searchHistoryRepository.deleteByUserId(user.getId());
        }
    }

    @Override
    public void deleteSearchHistoryItem(User user, Long historyId) {
        log.info("删除搜索历史项: userId={}, historyId={}", user != null ? user.getId() : "anonymous", historyId);

        SearchHistory history = searchHistoryRepository.findById(historyId)
                .orElseThrow(() -> new RuntimeException("搜索历史不存在"));

        if (user != null && !history.getUser().getId().equals(user.getId())) {
            throw new RuntimeException("无权限删除该搜索历史");
        }

        searchHistoryRepository.delete(history);
    }

    // 私有方法
    private Page<PodcastDto> searchPodcasts(String keyword, Long categoryId, Pageable pageable) {
        Page<com.podcast.model.Podcast> podcastPage;

        if (categoryId != null) {
            podcastPage = podcastRepository
                    .findByTitleContainingIgnoreCaseAndCategoryIdAndActiveTrue(
                            keyword, categoryId, pageable);
        } else {
            podcastPage = podcastRepository
                    .findByTitleContainingIgnoreCaseAndActiveTrue(keyword, pageable);
        }

        List<PodcastDto> podcastDtos = podcastPage.getContent().stream()
                .map(this::convertPodcastToDto)
                .collect(Collectors.toList());

        return new PageImpl<>(podcastDtos, pageable, podcastPage.getTotalElements());
    }

    private Page<EpisodeDto> searchEpisodes(String keyword, Long categoryId, Pageable pageable) {
        Page<com.podcast.model.Episode> episodePage;

        if (categoryId != null) {
            episodePage = episodeRepository
                    .findByTitleContainingIgnoreCaseAndPodcastCategoryId(
                            keyword, categoryId, pageable);
        } else {
            episodePage = episodeRepository
                    .findByTitleContainingIgnoreCase(keyword, pageable);
        }

        List<EpisodeDto> episodeDtos = episodePage.getContent().stream()
                .map(this::convertEpisodeToDto)
                .collect(Collectors.toList());

        return new PageImpl<>(episodeDtos, pageable, episodePage.getTotalElements());
    }

// backend/src/main/java/com/podcast/service/impl/SearchServiceImpl.java
// 确保 buildSearchFacets 方法正确实现

    private SearchFacets buildSearchFacets(String keyword) {
        // 构建搜索面（分类统计等）
        List<CategoryFacet> categoryFacets = categoryRepository
                .findAllActive()
                .stream()
                .map(category -> CategoryFacet.builder()
                        .id(category.getId())
                        .name(category.getName())
                        .count(podcastRepository.countByCategoryId(category.getId()))
                        .build())
                .collect(Collectors.toList());

        List<TypeFacet> typeFacets = Arrays.asList(
                TypeFacet.builder().type("podcast").count(podcastRepository.count()).build(),
                TypeFacet.builder().type("episode").count(episodeRepository.count()).build()
        );

        return SearchFacets.builder()
                .categories(categoryFacets)
                .types(typeFacets)
                .build();
    }

    private SearchHistoryDto convertToHistoryDto(SearchHistory history) {
        return SearchHistoryDto.builder()
                .id(history.getId())
                .userId(history.getUser() != null ? history.getUser().getId() : null)
                .keyword(history.getKeyword())
                .searchCount(history.getSearchCount())
                .lastSearched(history.getLastSearched())
                .createdAt(history.getCreatedAt())
                .build();
    }

    private PodcastDto convertPodcastToDto(com.podcast.model.Podcast podcast) {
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
                .subscriberCount(podcastRepository.countSubscribersByPodcastId(podcast.getId()))
                .episodeCount(podcastRepository.countEpisodesByPodcastId(podcast.getId()))
                .lastSync(podcast.getLastSync())
                .createdAt(podcast.getCreatedAt())
                .build();
    }

    private EpisodeDto convertEpisodeToDto(com.podcast.model.Episode episode) {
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
}