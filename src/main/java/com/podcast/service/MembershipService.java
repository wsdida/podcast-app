// backend/src/main/java/com/podcast/service/MembershipService.java
package com.podcast.service;

import com.podcast.dto.*;
import com.podcast.model.User;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface MembershipService {
    List<MembershipPlanDto> getPlans();
    UpgradeResultDto upgradeMembership(User user, UpgradeRequestDto request);
    MembershipStatusDto getMembershipStatus(User user);
    List<BenefitDto> getBenefits();
    PaginationDto<InvoiceDto> getInvoices(User user, Pageable pageable);
    boolean checkPermission(User user, String permission);
    List<BenefitDto> getPlanBenefits(Long planId);
}