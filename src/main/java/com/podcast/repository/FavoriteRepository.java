// backend/src/main/java/com/podcast/repository/FavoriteRepository.java
package com.podcast.repository;

import com.podcast.model.Favorite;
import com.podcast.model.User;
import com.podcast.model.Episode;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface FavoriteRepository extends JpaRepository<Favorite, Long> {
    Optional<Favorite> findByUserAndEpisode(User user, Episode episode);
    Boolean existsByUserAndEpisode(User user, Episode episode);
    Page<Favorite> findByUserOrderByCreatedAtDesc(User user, Pageable pageable);

    // 根据用户和单集ID查找收藏
    Optional<Favorite> findByUserAndEpisodeId(User user, Long episodeId);

    // 根据用户ID和单集ID删除收藏
    void deleteByUserIdAndEpisodeId(Long userId, Long episodeId);

    // 统计用户收藏数量
    Long countByUserId(Long userId);

    // 统计单集被收藏次数
    Long countByEpisodeId(Long episodeId);
    Long deleteByUserId(Long userId);
    // 添加缺少的方法
    Boolean existsByUserIdAndEpisodeId(Long userId, Long episodeId);
    Optional<Favorite> findByUserIdAndEpisodeId(Long userId, Long episodeId);


    @Query("SELECT f FROM Favorite f WHERE f.user.id = :userId ORDER BY f.createdAt DESC")
    List<Favorite> findByUserIdOrderByCreatedAtDesc(Long userId);

    @Query("SELECT COUNT(f) FROM Favorite f WHERE f.user.id = :userId")
    Long countFavoritesByUserId(Long userId);
}