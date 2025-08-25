// backend/src/main/java/com/podcast/service/impl/PlaylistServiceImpl.java
package com.podcast.service.impl;

import com.podcast.aspect.Cacheable;
import com.podcast.dto.*;
import com.podcast.model.*;
import com.podcast.repository.*;
import com.podcast.service.PlaylistService;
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
public class PlaylistServiceImpl implements PlaylistService {

    private final PlaylistRepository playlistRepository;
    private final PlaylistItemRepository playlistItemRepository;
    private final EpisodeRepository episodeRepository;
    private final UserRepository userRepository;
    private final PodcastServiceImpl podcastService;

    @Override
    @Cacheable
    public PlaylistDto createPlaylist(User user, PlaylistCreateRequest request) {
        log.info("创建播放列表: userId={}, name={}", user.getId(), request.getName());

        Playlist playlist = Playlist.builder()
                .user(user)
                .name(request.getName())
                .description(request.getDescription())
                .isPublic(request.getIsPublic())
                .playCount(0)
                .itemsCount(0)
                .build();

        Playlist savedPlaylist = playlistRepository.save(playlist);
        log.info("播放列表创建成功: playlistId={}", savedPlaylist.getId());

        return convertToDto(savedPlaylist);
    }

    @Override
    @Transactional(readOnly = true)
    public PaginationDto<PlaylistDto> getUserPlaylists(User user, Pageable pageable) {
        log.info("获取用户播放列表: userId={}", user.getId());

        Page<Playlist> playlistPage = playlistRepository.findByUser(user, pageable);

        List<PlaylistDto> playlistDtos = playlistPage.getContent().stream()
                .map(this::convertToDto)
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
    @Transactional(readOnly = true)
    public PlaylistDto getPlaylist(User user, Long playlistId) {
        log.info("获取播放列表详情: userId={}, playlistId={}", user.getId(), playlistId);

        Playlist playlist = playlistRepository.findByUserAndId(user, playlistId)
                .orElseThrow(() -> new RuntimeException("播放列表不存在或无权限访问"));

        return convertToDtoWithItems(playlist);
    }

    @Override
    public PlaylistDto updatePlaylist(User user, Long playlistId, PlaylistUpdateRequest request) {
        log.info("更新播放列表: userId={}, playlistId={}", user.getId(), playlistId);

        Playlist playlist = playlistRepository.findByUserAndId(user, playlistId)
                .orElseThrow(() -> new RuntimeException("播放列表不存在或无权限访问"));

        if (request.getName() != null) {
            playlist.setName(request.getName());
        }
        if (request.getDescription() != null) {
            playlist.setDescription(request.getDescription());
        }
        if (request.getIsPublic() != null) {
            playlist.setIsPublic(request.getIsPublic());
        }

        Playlist updatedPlaylist = playlistRepository.save(playlist);
        log.info("播放列表更新成功: playlistId={}", playlistId);

        return convertToDto(updatedPlaylist);
    }

    @Override
    public void deletePlaylist(User user, Long playlistId) {
        log.info("删除播放列表: userId={}, playlistId={}", user.getId(), playlistId);

        Playlist playlist = playlistRepository.findByUserAndId(user, playlistId)
                .orElseThrow(() -> new RuntimeException("播放列表不存在或无权限访问"));

        playlistRepository.delete(playlist);
        log.info("播放列表删除成功: playlistId={}", playlistId);
    }

    @Override
    public PlaylistItemDto addEpisode(User user, Long playlistId, Long episodeId) {
        log.info("添加单集到播放列表: userId={}, playlistId={}, episodeId={}",
                user.getId(), playlistId, episodeId);

        // 验证播放列表权限
        Playlist playlist = playlistRepository.findByUserAndId(user, playlistId)
                .orElseThrow(() -> new RuntimeException("播放列表不存在或无权限访问"));

        // 验证单集存在
        Episode episode = episodeRepository.findById(episodeId)
                .orElseThrow(() -> new RuntimeException("单集不存在"));

        // 检查是否已存在
        if (playlistItemRepository.existsByPlaylistIdAndEpisodeId(playlistId, episodeId)) {
            throw new RuntimeException("该单集已在播放列表中");
        }

        // 获取下一个排序序号
        Long itemCount = playlistItemRepository.countByPlaylistId(playlistId);
        int nextSortOrder = itemCount.intValue() + 1;

        // 创建播放列表项
        PlaylistItem playlistItem = PlaylistItem.builder()
                .playlist(playlist)
                .episode(episode)
                .sortOrder(nextSortOrder)
                .build();

        PlaylistItem savedItem = playlistItemRepository.save(playlistItem);

        // 更新播放列表项数
        playlist.setItemsCount(playlist.getItemsCount() + 1);
        playlistRepository.save(playlist);

        log.info("单集添加成功: itemId={}", savedItem.getId());

        return convertToItemDto(savedItem);
    }

    @Override
    public void removeEpisode(User user, Long playlistId, Long episodeId) {
        log.info("从播放列表移除单集: userId={}, playlistId={}, episodeId={}",
                user.getId(), playlistId, episodeId);

        // 验证播放列表权限
        Playlist playlist = playlistRepository.findByUserAndId(user, playlistId)
                .orElseThrow(() -> new RuntimeException("播放列表不存在或无权限访问"));

        // 检查项是否存在
        PlaylistItem playlistItem = playlistItemRepository
                .findByPlaylistIdAndEpisodeId(playlistId, episodeId)
                .orElseThrow(() -> new RuntimeException("该单集不在播放列表中"));

        // 删除播放列表项
        playlistItemRepository.delete(playlistItem);

        // 更新播放列表项数
        playlist.setItemsCount(playlist.getItemsCount() - 1);
        playlistRepository.save(playlist);

        log.info("单集移除成功: playlistId={}, episodeId={}", playlistId, episodeId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<PlaylistDto> getUserPublicPlaylists(Long userId) {
        log.info("获取用户公开播放列表: userId={}", userId);

        List<Playlist> playlists = playlistRepository.findPublicByUserId(userId);

        return playlists.stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public Long getUserPlaylistCount(Long userId) {
        return playlistRepository.countByUserId(userId);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean isEpisodeInPlaylist(User user, Long playlistId, Long episodeId) {
        Playlist playlist = playlistRepository.findByUserAndId(user, playlistId)
                .orElseThrow(() -> new RuntimeException("播放列表不存在或无权限访问"));

        return playlistItemRepository.existsByPlaylistIdAndEpisodeId(playlistId, episodeId);
    }

    // 转换方法
    private PlaylistDto convertToDto(Playlist playlist) {
        return PlaylistDto.builder()
                .id(playlist.getId())
                .userId(playlist.getUser().getId())
                .name(playlist.getName())
                .description(playlist.getDescription())
                .isPublic(playlist.getIsPublic())
                .playCount(playlist.getPlayCount())
                .itemsCount(playlist.getItemsCount())
                .createdAt(playlist.getCreatedAt())
                .updatedAt(playlist.getUpdatedAt())
                .build();
    }

    private PlaylistDto convertToDtoWithItems(Playlist playlist) {
        PlaylistDto dto = convertToDto(playlist);

        List<PlaylistItem> items = playlistItemRepository
                .findByPlaylistIdOrderBySortOrder(playlist.getId());

        List<PlaylistItemDto> itemDtos = items.stream()
                .map(this::convertToItemDto)
                .collect(Collectors.toList());

        dto.setItems(itemDtos);
        return dto;
    }

    private PlaylistItemDto convertToItemDto(PlaylistItem item) {
        return PlaylistItemDto.builder()
                .id(item.getId())
                .playlistId(item.getPlaylist().getId())
                .episode(podcastService.convertEpisodeToDto(item.getEpisode(), null))
                .sortOrder(item.getSortOrder())
                .addedAt(item.getAddedAt())
                .build();
    }
}