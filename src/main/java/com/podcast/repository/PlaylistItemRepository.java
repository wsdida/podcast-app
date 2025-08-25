// backend/src/main/java/com/podcast/repository/PlaylistItemRepository.java
package com.podcast.repository;

import com.podcast.model.Playlist;
import com.podcast.model.PlaylistItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PlaylistItemRepository extends JpaRepository<PlaylistItem, Long> {
    List<PlaylistItem> findByPlaylistOrderBySortOrder(Playlist playlist);

    @Query("SELECT pi FROM PlaylistItem pi WHERE pi.playlist.id = :playlistId ORDER BY pi.sortOrder")
    List<PlaylistItem> findByPlaylistIdOrderBySortOrder(Long playlistId);

    Optional<PlaylistItem> findByPlaylistIdAndEpisodeId(Long playlistId, Long episodeId);

    void deleteByPlaylistIdAndEpisodeId(Long playlistId, Long episodeId);


    @Query("SELECT COUNT(pi) FROM PlaylistItem pi WHERE pi.playlist.id = :playlistId")
    Long countByPlaylistId(Long playlistId);

    Boolean existsByPlaylistIdAndEpisodeId(Long playlistId, Long episodeId);

}