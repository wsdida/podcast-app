// backend/src/main/java/com/podcast/repository/PlanBenefitRepository.java
package com.podcast.repository;

import com.podcast.model.PlanBenefit;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PlanBenefitRepository extends JpaRepository<PlanBenefit, Long> {
    List<PlanBenefit> findByPlanIdOrderBySortOrder(Long planId);
}