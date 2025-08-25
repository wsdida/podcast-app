package com.podcast.service;

import com.podcast.dto.*;
import com.podcast.model.User;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface PodcastService {
    PodcastDto subscribeRss(String rssUrl, User user);
    SyncResult syncPodcast(Long podcastId);
    PodcastDto getPodcast(Long id, User user);
    PaginationDto<EpisodeDto> getEpisodes(Long podcastId, Pageable pageable, User user);
    PaginationDto<PodcastDto> getAllPodcasts(Pageable pageable);
    PaginationDto<PodcastDto> getPodcastsByCategory(Long categoryId, Pageable pageable);
    PaginationDto<PodcastDto> getPodcastsByCategory(Long categoryId, Pageable pageable, User user);
    List<CategoryDto> getAllCategories();
    CategoryDto getCategory(Long id);
    void unsubscribePodcast(Long podcastId, User user);
    PaginationDto<PodcastDto> searchPodcasts(String keyword, Pageable pageable);
    PaginationDto<PodcastDto> getLatestPodcasts(Pageable pageable);
    PaginationDto<PodcastDto> getRecommendedPodcastsForUser(User user, Pageable pageable);
    PaginationDto<PodcastDto> getPopularPodcasts(Pageable pageable);
    PodcastDto subscribePodcast(Long podcastId, User user);

}