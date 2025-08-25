// backend/src/main/java/com/podcast/service/PlayerService.java
package com.podcast.service;

import com.podcast.dto.*;
import com.podcast.model.User;
import org.springframework.data.domain.Pageable;

public interface PlayerService {
    void startPlay(Long userId, Long episodeId);
    void updateProgress(Long userId, Long episodeId, Integer progress, Integer duration);
    PaginationDto<PlayHistoryDto> getPlayHistory(Long userId, Pageable pageable);
    void deletePlayHistory(Long userId, Long historyId);
    PlaylistDto createPlaylist(Long userId, PlaylistDto playlistDto);
    PlaylistDto getPlaylist(Long userId, Long playlistId);
    PaginationDto<PlaylistDto> getUserPlaylists(Long userId, Pageable pageable);
    PlaylistDto addEpisodeToPlaylist(Long userId, Long playlistId, Long episodeId);
    void removeEpisodeFromPlaylist(Long userId, Long playlistId, Long episodeId);
    void deletePlaylist(Long userId, Long playlistId);
    void clearPlaylist(Long userId, Long playlistId);
}