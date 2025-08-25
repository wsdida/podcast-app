// backend/src/main/java/com/podcast/service/PlaylistService.java
package com.podcast.service;

import com.podcast.dto.*;
import com.podcast.model.User;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface PlaylistService {
    PlaylistDto createPlaylist(User user, PlaylistCreateRequest request);
    PaginationDto<PlaylistDto> getUserPlaylists(User user, Pageable pageable);
    PlaylistDto getPlaylist(User user, Long playlistId);
    PlaylistDto updatePlaylist(User user, Long playlistId, PlaylistUpdateRequest request);
    void deletePlaylist(User user, Long playlistId);
    PlaylistItemDto addEpisode(User user, Long playlistId, Long episodeId);
    void removeEpisode(User user, Long playlistId, Long episodeId);
    List<PlaylistDto> getUserPublicPlaylists(Long userId);
    Long getUserPlaylistCount(Long userId);
    boolean isEpisodeInPlaylist(User user, Long playlistId, Long episodeId);
}