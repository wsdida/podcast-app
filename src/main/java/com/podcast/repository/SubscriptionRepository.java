package com.podcast.repository;

import com.podcast.model.Subscription;
import com.podcast.model.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SubscriptionRepository extends JpaRepository<Subscription, Long> {
    Optional<Subscription> findByUserAndPodcast(User user, com.podcast.model.Podcast podcast);
    List<Subscription> findByUserAndActiveTrue(User user);

    @Query("SELECT s.podcast.id FROM Subscription s WHERE s.user.id = :userId AND s.active = true")
    List<Long> findSubscribedPodcastIdsByUserId(Long userId);

    Page<Subscription> findByUser(User user, Pageable pageable);

    Boolean existsByUserAndPodcastAndActiveTrue(User user, com.podcast.model.Podcast podcast);

    // 添加缺失的方法
    Page<Subscription> findByUserAndActiveTrueOrderByCreatedAtDesc(User user, Pageable pageable);

    // 其他可能需要的方法
    List<Subscription> findByPodcastIdAndActiveTrue(Long podcastId);

    @Query("SELECT COUNT(s) FROM Subscription s WHERE s.podcast.id = :podcastId AND s.active = true")
    Long countByPodcastIdAndActiveTrue(Long podcastId);
    Long deleteByUserId(Long userId);
    Long countByUserId(Long userId);
}