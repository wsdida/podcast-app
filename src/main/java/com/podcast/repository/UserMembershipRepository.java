// backend/src/main/java/com/podcast/repository/UserMembershipRepository.java
package com.podcast.repository;

import com.podcast.model.User;
import com.podcast.model.UserMembership;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.Optional;

@Repository
public interface UserMembershipRepository extends JpaRepository<UserMembership, Long> {
    Optional<UserMembership> findByUser(User user);

    @Query("SELECT um FROM UserMembership um WHERE um.user.id = :userId AND um.active = true AND um.expiryDate > :now")
    Optional<UserMembership> findActiveMembershipByUserId(Long userId, LocalDateTime now);
}