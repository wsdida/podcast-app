// backend/src/main/java/com/podcast/repository/PlaylistRepository.java
package com.podcast.repository;

import com.podcast.model.Playlist;
import com.podcast.model.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PlaylistRepository extends JpaRepository<Playlist, Long> {
    Page<Playlist> findByUser(User user, Pageable pageable);
    List<Playlist> findByUserOrderByCreatedAtDesc(User user);
    Optional<Playlist> findByUserAndId(User user, Long id);


    @Query("SELECT p FROM Playlist p WHERE p.user.id = :userId ORDER BY p.createdAt DESC")
    List<Playlist> findByUserIdOrderByCreatedAtDesc(Long userId);

    @Query("SELECT p FROM Playlist p WHERE p.user.id = :userId AND p.isPublic = true ORDER BY p.createdAt DESC")
    List<Playlist> findPublicByUserId(Long userId);


    @Query("SELECT COUNT(p) FROM Playlist p WHERE p.user.id = :userId")
    Long countByUserId(Long userId);
    Long deleteByUserId(Long userId);

}