// backend/src/main/java/com/podcast/repository/CommentRepository.java
package com.podcast.repository;

import com.podcast.model.Comment;
import com.podcast.model.Episode;
import com.podcast.model.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CommentRepository extends JpaRepository<Comment, Long> {
    Page<Comment> findByEpisodeAndParentIsNullOrderByCreatedAtDesc(Episode episode, Pageable pageable);

    List<Comment> findByParentOrderByCreatedAtAsc(Comment parent);

    Page<Comment> findByUserOrderByCreatedAtDesc(User user, Pageable pageable);

    @Query("SELECT c FROM Comment c WHERE c.episode.id = :episodeId AND c.parent IS NULL AND c.approved = true ORDER BY c.createdAt DESC")
    Page<Comment> findApprovedRootCommentsByEpisodeId(Long episodeId, Pageable pageable);

    Long countByEpisodeId(Long episodeId);
}