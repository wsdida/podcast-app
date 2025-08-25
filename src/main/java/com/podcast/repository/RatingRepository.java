// backend/src/main/java/com/podcast/repository/RatingRepository.java
package com.podcast.repository;

import com.podcast.model.Rating;
import com.podcast.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface RatingRepository extends JpaRepository<Rating, Long> {
    Optional<Rating> findByUserAndPodcast(User user, com.podcast.model.Podcast podcast);

    @Query("SELECT AVG(r.rating) FROM Rating r WHERE r.podcast.id = :podcastId")
    Double findAverageRatingByPodcastId(Long podcastId);

    Long countByPodcastId(Long podcastId);
}