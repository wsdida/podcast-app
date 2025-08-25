// backend/src/main/java/com/podcast/repository/BenefitRepository.java
package com.podcast.repository;

import com.podcast.model.Benefit;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BenefitRepository extends JpaRepository<Benefit, Long> {
    List<Benefit> findByActiveTrue();

    @Query("SELECT b FROM Benefit b JOIN PlanBenefit pb ON b.id = pb.benefit.id WHERE pb.plan.id = :planId AND b.active = true ORDER BY pb.sortOrder")
    List<Benefit> findBenefitsByPlanId(Long planId);
}