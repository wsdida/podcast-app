// backend/src/main/java/com/podcast/repository/MembershipPlanRepository.java
package com.podcast.repository;

import com.podcast.model.MembershipPlan;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface MembershipPlanRepository extends JpaRepository<MembershipPlan, Long> {
    Optional<MembershipPlan> findByCode(String code);
    List<MembershipPlan> findByActiveTrueOrderBySortOrder();

    @Query("SELECT mp FROM MembershipPlan mp WHERE mp.active = true ORDER BY mp.sortOrder")
    List<MembershipPlan> findAllActive();
}