package com.podcast.repository;

import com.podcast.model.Podcast;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface PodcastRepository extends JpaRepository<Podcast, Long> {
    Optional<Podcast> findByRssUrl(String rssUrl);
    Boolean existsByRssUrl(String rssUrl);

    @Query("SELECT p FROM Podcast p WHERE p.active = true")
    Page<Podcast> findAllActive(Pageable pageable);

    @Query("SELECT p FROM Podcast p WHERE p.category.id = :categoryId AND p.active = true")
    Page<Podcast> findByCategoryId(Long categoryId, Pageable pageable);

    @Query("SELECT COUNT(s) FROM Subscription s WHERE s.podcast.id = :podcastId AND s.active = true")
    Long countSubscribersByPodcastId(Long podcastId);

    @Query("SELECT COUNT(e) FROM Episode e WHERE e.podcast.id = :podcastId")
    Long countEpisodesByPodcastId(Long podcastId);

    Page<Podcast> findByTitleContainingIgnoreCase(String title, Pageable pageable);

    @Query("SELECT p FROM Podcast p WHERE p.active = true ORDER BY p.createdAt DESC")
    Page<Podcast> findLatestPodcasts(Pageable pageable);

    @Query("SELECT p FROM Podcast p " +
            "LEFT JOIN Subscription s ON s.podcast.id = p.id " +
            "WHERE p.active = true " +
            "AND p.category.id IN :categoryIds " +
            "AND p.id NOT IN (SELECT sub.podcast.id FROM Subscription sub WHERE sub.user.id = :userId AND sub.active = true) " +
            "GROUP BY p " +
            "ORDER BY COUNT(s.id) DESC")
    Page<Podcast> findRecommendedPodcasts(@Param("userId") Long userId,
                                          @Param("categoryIds") List<Long> categoryIds,
                                          Pageable pageable);

    @Query("SELECT p FROM Podcast p " +
            "LEFT JOIN Subscription s ON s.podcast.id = p.id " +
            "WHERE p.active = true " +
            "GROUP BY p " +
            "ORDER BY COUNT(s.id) DESC, p.createdAt DESC")
    Page<Podcast> findPopularPodcasts(Pageable pageable);
    @Query("SELECT p FROM Podcast p WHERE p.lastSync IS NULL OR p.lastSync < :cutoffTime")
    List<Podcast> findByLastSyncBefore(LocalDateTime cutoffTime);

    @Query("SELECT p FROM Podcast p WHERE p.active = true AND LOWER(p.title) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    Page<Podcast> findByTitleContainingIgnoreCaseAndActiveTrue(String keyword, Pageable pageable);

    @Query("SELECT p FROM Podcast p WHERE p.active = true AND LOWER(p.title) LIKE LOWER(CONCAT('%', :keyword, '%')) AND p.category.id = :categoryId")
    Page<Podcast> findByTitleContainingIgnoreCaseAndCategoryIdAndActiveTrue(String keyword, Long categoryId, Pageable pageable);

    @Query("SELECT p.title FROM Podcast p WHERE LOWER(p.title) LIKE LOWER(CONCAT('%', :keyword, '%')) ORDER BY p.createdAt DESC")
    List<String> findTop10ByTitleContainingIgnoreCase(String keyword);
    @Query("SELECT p FROM Podcast p WHERE p.active = true")
    List<Podcast> findAllActive();

    Long countByCategoryId(Long categoryId);
    @Query("SELECT p FROM Podcast p WHERE p.category.id = :categoryId AND p.active = true ORDER BY p.createdAt DESC")
    Page<Podcast> findByCategoryIdAndActiveTrue(Long categoryId, Pageable pageable);


}