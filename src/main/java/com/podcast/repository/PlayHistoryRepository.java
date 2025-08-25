// backend/src/main/java/com/podcast/repository/PlayHistoryRepository.java
package com.podcast.repository;

import com.podcast.model.PlayHistory;
import com.podcast.model.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PlayHistoryRepository extends JpaRepository<PlayHistory, Long> {
    Page<PlayHistory> findByUserOrderByPlayedAtDesc(User user, Pageable pageable);

    @Query("SELECT h FROM PlayHistory h WHERE h.user.id = :userId AND h.episode.id = :episodeId ORDER BY h.playedAt DESC")
    List<PlayHistory> findLatestByUserAndEpisode(Long userId, Long episodeId);

    void deleteByUserAndId(User user, Long id);
    List<PlayHistory> findByUserId(Long userId);
    Long deleteByUserId(Long userId);
    Long countByUserId(Long userId);


    // 添加缺少的方法
    Optional<PlayHistory> findByUserIdAndEpisodeId(Long userId, Long episodeId);
    Boolean existsByUserIdAndEpisodeId(Long userId, Long episodeId);

    void deleteByUserIdAndEpisodeId(Long userId, Long episodeId);

    Long countByEpisodeId(Long episodeId);



    @Query("SELECT h FROM PlayHistory h WHERE h.user.id = :userId AND h.completed = true")
    Page<PlayHistory> findCompletedByUserId(Long userId, Pageable pageable);

    @Query("SELECT COUNT(h) FROM PlayHistory h WHERE h.user.id = :userId")
    Long countHistoryByUserId(Long userId);
}