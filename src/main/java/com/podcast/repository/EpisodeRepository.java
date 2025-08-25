package com.podcast.repository;

import com.podcast.model.Episode;
import com.podcast.model.Podcast;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface EpisodeRepository extends JpaRepository<Episode, Long> {
    Page<Episode> findByPodcast(Podcast podcast, Pageable pageable);

    @Query("SELECT e FROM Episode e WHERE e.podcast.id = :podcastId ORDER BY e.publishDate DESC")
    Page<Episode> findByPodcastIdOrderByPublishDateDesc(Long podcastId, Pageable pageable);

    Optional<Episode> findByGuid(String guid);
    Boolean existsByGuid(String guid);

    @Query("SELECT e FROM Episode e WHERE e.podcast.id = :podcastId AND e.title LIKE %:keyword%")
    Page<Episode> findByPodcastIdAndTitleContaining(Long podcastId, String keyword, Pageable pageable);

    @Query("SELECT e FROM Episode e WHERE e.podcast.id IN :podcastIds ORDER BY e.publishDate DESC")
    Page<Episode> findByPodcastIdsOrderByPublishDateDesc(List<Long> podcastIds, Pageable pageable);

    Page<Episode> findByTitleContainingIgnoreCase(String keyword, Pageable pageable);

    @Query("SELECT e FROM Episode e WHERE LOWER(e.title) LIKE LOWER(CONCAT('%', :keyword, '%')) AND e.podcast.category.id = :categoryId")
    Page<Episode> findByTitleContainingIgnoreCaseAndPodcastCategoryId(String keyword, Long categoryId, Pageable pageable);
    @Query("SELECT e FROM Episode e WHERE e.podcast.active = true ORDER BY e.publishDate DESC")
    Page<Episode> findByPodcastActiveTrueOrderByPublishDateDesc(Pageable pageable);
}