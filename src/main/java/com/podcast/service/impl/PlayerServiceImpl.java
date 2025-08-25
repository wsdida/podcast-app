// backend/src/main/java/com/podcast/service/impl/PlayerServiceImpl.java
package com.podcast.service.impl;

import com.podcast.aspect.Cacheable;
import com.podcast.dto.*;
import com.podcast.model.*;
import com.podcast.repository.*;
import com.podcast.service.PlayerService;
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
public class PlayerServiceImpl implements PlayerService {

    private final PlayHistoryRepository playHistoryRepository;
    private final PlaylistRepository playlistRepository;
    private final PlaylistItemRepository playlistItemRepository;
    private final EpisodeRepository episodeRepository;
    private final UserRepository userRepository;

    @Override
    @Cacheable
    public void startPlay(Long userId, Long episodeId) {
        log.info("开始播放: userId={}, episodeId={}", userId, episodeId);

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("用户不存在"));

        Episode episode = episodeRepository.findById(episodeId)
                .orElseThrow(() -> new RuntimeException("单集不存在"));

        // 记录播放开始时间
        PlayHistory playHistory = PlayHistory.builder()
                .user(user)
                .episode(episode)
                .progress(0)
                .playedAt(LocalDateTime.now())
                .build();

        playHistoryRepository.save(playHistory);
        log.info("播放记录已创建: historyId={}", playHistory.getId());
    }

    @Override
    public void updateProgress(Long userId, Long episodeId, Integer progress, Integer duration) {
        log.info("更新播放进度: userId={}, episodeId={}, progress={}", userId, episodeId, progress);

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("用户不存在"));

        Episode episode = episodeRepository.findById(episodeId)
                .orElseThrow(() -> new RuntimeException("单集不存在"));

        // 查找最近的播放记录
        List<PlayHistory> recentHistories = playHistoryRepository
                .findLatestByUserAndEpisode(userId, episodeId);

        PlayHistory playHistory;
        if (recentHistories.isEmpty()) {
            // 创建新的播放记录
            playHistory = PlayHistory.builder()
                    .user(user)
                    .episode(episode)
                    .progress(progress)
                    .duration(duration)
                    .playedAt(LocalDateTime.now())
                    .build();
        } else {
            // 更新最近的播放记录
            playHistory = recentHistories.get(0);
            playHistory.setProgress(progress);
            playHistory.setDuration(duration);

            // 判断是否完成播放（播放进度超过总时长的95%）
            if (duration != null && duration > 0 && progress >= duration * 0.95) {
                playHistory.setCompleted(true);
            }
        }

        playHistoryRepository.save(playHistory);
        log.info("播放进度已更新: historyId={}", playHistory.getId());
    }

    @Override
    @Transactional(readOnly = true)
    public PaginationDto<PlayHistoryDto> getPlayHistory(Long userId, Pageable pageable) {
        log.info("获取播放历史: userId={}", userId);

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("用户不存在"));

        Page<PlayHistory> historyPage = playHistoryRepository
                .findByUserOrderByPlayedAtDesc(user, pageable);

        List<PlayHistoryDto> historyDtos = historyPage.getContent().stream()
                .map(this::convertToHistoryDto)
                .collect(Collectors.toList());

        return PaginationDto.<PlayHistoryDto>builder()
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
    public void deletePlayHistory(Long userId, Long historyId) {
        log.info("删除播放历史: userId={}, historyId={}", userId, historyId);

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("用户不存在"));

        playHistoryRepository.deleteByUserAndId(user, historyId);
        log.info("播放历史已删除: historyId={}", historyId);
    }

    @Override
    public PlaylistDto createPlaylist(Long userId, PlaylistDto playlistDto) {
        log.info("创建播放列表: userId={}, name={}", userId, playlistDto.getName());

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("用户不存在"));

        Playlist playlist = Playlist.builder()
                .user(user)
                .name(playlistDto.getName())
                .description(playlistDto.getDescription())
                .isPublic(playlistDto.getIsPublic())
                .build();

        Playlist savedPlaylist = playlistRepository.save(playlist);
        log.info("播放列表创建成功: playlistId={}", savedPlaylist.getId());

        return convertToPlaylistDto(savedPlaylist);
    }

    @Override
    @Transactional(readOnly = true)
    public PlaylistDto getPlaylist(Long userId, Long playlistId) {
        log.info("获取播放列表详情: userId={}, playlistId={}", userId, playlistId);

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("用户不存在"));

        Playlist playlist = playlistRepository.findByUserAndId(user, playlistId)
                .orElseThrow(() -> new RuntimeException("播放列表不存在"));

        return convertToPlaylistDto(playlist);
    }

    @Override
    @Transactional(readOnly = true)
    @Cacheable()
    public PaginationDto<PlaylistDto> getUserPlaylists(Long userId, Pageable pageable) {
        log.info("获取用户播放列表: userId={}", userId);

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("用户不存在"));

        Page<Playlist> playlistPage = playlistRepository.findByUser(user, pageable);

        List<PlaylistDto> playlistDtos = playlistPage.getContent().stream()
                .map(this::convertToPlaylistDto)
                .collect(Collectors.toList());

        return PaginationDto.<PlaylistDto>builder()
                .content(playlistDtos)
                .page(playlistPage.getNumber())
                .size(playlistPage.getSize())
                .totalElements(playlistPage.getTotalElements())
                .totalPages(playlistPage.getTotalPages())
                .first(playlistPage.isFirst())
                .last(playlistPage.isLast())
                .build();
    }

    @Override
    public PlaylistDto addEpisodeToPlaylist(Long userId, Long playlistId, Long episodeId) {
        log.info("添加单集到播放列表: userId={}, playlistId={}, episodeId={}", userId, playlistId, episodeId);

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("用户不存在"));

        Playlist playlist = playlistRepository.findByUserAndId(user, playlistId)
                .orElseThrow(() -> new RuntimeException("播放列表不存在"));

        Episode episode = episodeRepository.findById(episodeId)
                .orElseThrow(() -> new RuntimeException("单集不存在"));

        // 检查是否已存在
        if (playlistItemRepository.findByPlaylistIdAndEpisodeId(playlistId, episodeId).isPresent()) {
            log.info("单集已存在于播放列表中");
            return convertToPlaylistDto(playlist);
        }

        // 获取下一个排序序号
        List<PlaylistItem> items = playlistItemRepository
                .findByPlaylistIdOrderBySortOrder(playlistId);
        int nextSortOrder = items.isEmpty() ? 1 : items.size() + 1;

        // 创建播放列表项
        PlaylistItem playlistItem = PlaylistItem.builder()
                .playlist(playlist)
                .episode(episode)
                .sortOrder(nextSortOrder)
                .build();

        playlistItemRepository.save(playlistItem);

        // 更新播放列表项数
        playlist.setItemsCount(playlist.getItemsCount() + 1);
        playlistRepository.save(playlist);

        log.info("单集已添加到播放列表: itemId={}", playlistItem.getId());
        return convertToPlaylistDto(playlist);
    }

    @Override
    public void removeEpisodeFromPlaylist(Long userId, Long playlistId, Long episodeId) {
        log.info("从播放列表移除单集: userId={}, playlistId={}, episodeId={}", userId, playlistId, episodeId);

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("用户不存在"));

        Playlist playlist = playlistRepository.findByUserAndId(user, playlistId)
                .orElseThrow(() -> new RuntimeException("播放列表不存在"));

        // 删除播放列表项
        playlistItemRepository.deleteByPlaylistIdAndEpisodeId(playlistId, episodeId);

        // 更新播放列表项数
        playlist.setItemsCount(playlist.getItemsCount() - 1);
        playlistRepository.save(playlist);

        log.info("单集已从播放列表移除: playlistId={}, episodeId={}", playlistId, episodeId);
    }

    @Override
    public void deletePlaylist(Long userId, Long playlistId) {
        log.info("删除播放列表: userId={}, playlistId={}", userId, playlistId);

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("用户不存在"));

        Playlist playlist = playlistRepository.findByUserAndId(user, playlistId)
                .orElseThrow(() -> new RuntimeException("播放列表不存在"));

        playlistRepository.delete(playlist);
        log.info("播放列表已删除: playlistId={}", playlistId);
    }

    @Override
    public void clearPlaylist(Long userId, Long playlistId) {
        log.info("清空播放列表: userId={}, playlistId={}", userId, playlistId);

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("用户不存在"));

        Playlist playlist = playlistRepository.findByUserAndId(user, playlistId)
                .orElseThrow(() -> new RuntimeException("播放列表不存在"));

        // 删除所有播放列表项
        List<PlaylistItem> items = playlistItemRepository
                .findByPlaylistIdOrderBySortOrder(playlistId);
        playlistItemRepository.deleteAll(items);

        // 更新播放列表项数
        playlist.setItemsCount(0);
        playlistRepository.save(playlist);

        log.info("播放列表已清空: playlistId={}", playlistId);
    }

    private PlayHistoryDto convertToHistoryDto(PlayHistory history) {
        return PlayHistoryDto.builder()
                .id(history.getId())
                .userId(history.getUser().getId())
                .episode(convertEpisodeToDto(history.getEpisode()))
                .progress(history.getProgress())
                .duration(history.getDuration())
                .isCompleted(history.getCompleted())
                .playedAt(history.getPlayedAt())
                .createdAt(history.getCreatedAt())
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

    private PlaylistDto convertToPlaylistDto(Playlist playlist) {
        List<PlaylistItem> items = playlistItemRepository
                .findByPlaylistIdOrderBySortOrder(playlist.getId());

        List<PlaylistItemDto> itemDtos = items.stream()
                .map(this::convertToItemDto)
                .collect(Collectors.toList());

        return PlaylistDto.builder()
                .id(playlist.getId())
                .userId(playlist.getUser().getId())
                .name(playlist.getName())
                .description(playlist.getDescription())
                .isPublic(playlist.getIsPublic())
                .playCount(playlist.getPlayCount())
                .itemsCount(playlist.getItemsCount())
                .items(itemDtos)
                .createdAt(playlist.getCreatedAt())
                .updatedAt(playlist.getUpdatedAt())
                .build();
    }

    private PlaylistItemDto convertToItemDto(PlaylistItem item) {
        return PlaylistItemDto.builder()
                .id(item.getId())
                .playlistId(item.getPlaylist().getId())
                .episode(convertEpisodeToDto(item.getEpisode()))
                .sortOrder(item.getSortOrder())
                .addedAt(item.getAddedAt())
                .build();
    }
}