package com.podcast.service.impl;

import com.podcast.aspect.Cacheable;
import com.podcast.dto.EpisodeDto;
import com.podcast.dto.PaginationDto;
import com.podcast.model.Episode;
import com.podcast.model.PlayHistory;
import com.podcast.model.User;
import com.podcast.repository.EpisodeRepository;
import com.podcast.repository.FavoriteRepository;
import com.podcast.repository.PlayHistoryRepository;
import com.podcast.service.EpisodeService;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@RequiredArgsConstructor
@Slf4j
@Service
public class EpisodeServiceImpl implements EpisodeService {
   private final EpisodeRepository episodeRepository;
   private final FavoriteRepository favoriteRepository;
   private final PlayHistoryRepository playHistoryRepository;

    @Override
    @Transactional(readOnly = true)
    @Cacheable
    public PaginationDto<EpisodeDto> getLatestEpisodes(Pageable pageable, User user) {
        log.info("获取最新单集");

        Page<Episode> episodePage = episodeRepository
                .findByPodcastActiveTrueOrderByPublishDateDesc(pageable);

        List<EpisodeDto> episodeDtos = episodePage.getContent().stream()
                .map(episode -> convertToDto(episode, user)) // 使用转换方法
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

    private EpisodeDto convertToDto(Episode episode, User user) {
        EpisodeDto.EpisodeDtoBuilder builder = EpisodeDto.builder()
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
                .createdAt(episode.getCreatedAt());

        // 添加播客相关信息
        if (episode.getPodcast() != null) {
            builder.podcastTitle(episode.getPodcast().getTitle());
            builder.podcastAuthor(episode.getPodcast().getAuthor());
            builder.podcastImageUrl(episode.getPodcast().getImageUrl());
        }

        // 如果用户已登录，检查收藏和播放状态
        if (user != null) {
            try {
                // 检查是否已收藏
                boolean isFavorite = favoriteRepository
                        .existsByUserIdAndEpisodeId(user.getId(), episode.getId());
                builder.isFavorite(isFavorite);

                // 检查播放历史
                Optional<PlayHistory> playHistory = playHistoryRepository
                        .findByUserIdAndEpisodeId(user.getId(), episode.getId());
                if (playHistory.isPresent()) {
                    builder.isPlayed(playHistory.get().getCompleted());
                    builder.playProgress(playHistory.get().getProgress());
                }
            } catch (Exception e) {
                log.warn("检查用户状态时发生错误: {}", e.getMessage());
                // 即使检查失败也继续，不影响主要功能
            }
        }

        // 添加图片URL（如果有）
        if (episode.getPodcast() != null && episode.getPodcast().getImageUrl() != null) {
            builder.imageUrl(episode.getPodcast().getImageUrl());
        }

        return builder.build();
    }
}
