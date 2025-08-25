// backend/src/main/java/com/podcast/controller/MembershipController.java
package com.podcast.controller;

import com.podcast.dto.*;
import com.podcast.model.User;
import com.podcast.security.CurrentUser;
import com.podcast.service.MembershipService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/membership")
@RequiredArgsConstructor
public class MembershipController {

    private final MembershipService membershipService;

    @GetMapping("/plans")
    public ResponseEntity<List<MembershipPlanDto>> getPlans() {
        try {
            log.info("获取会员计划列表");
            List<MembershipPlanDto> plans = membershipService.getPlans();
            return ResponseEntity.ok(plans);
        } catch (Exception e) {
            log.error("获取会员计划失败: {}", e.getMessage());
            throw new RuntimeException("获取会员计划失败: " + e.getMessage());
        }
    }

    @GetMapping("/status")
    public ResponseEntity<MembershipStatusDto> getMembershipStatus(@CurrentUser User user) {
        try {
            log.info("获取会员状态: userId={}", user.getId());
            MembershipStatusDto status = membershipService.getMembershipStatus(user);
            return ResponseEntity.ok(status);
        } catch (Exception e) {
            log.error("获取会员状态失败: {}", e.getMessage());
            throw new RuntimeException("获取会员状态失败: " + e.getMessage());
        }
    }

    @PostMapping("/upgrade")
    public ResponseEntity<UpgradeResultDto> upgradeMembership(
            @RequestBody UpgradeRequestDto request,
            @CurrentUser User user) {
        try {
            log.info("升级会员: userId={}, planId={}", user.getId(), request.getPlanId());
            UpgradeResultDto result = membershipService.upgradeMembership(user, request);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            log.error("升级会员失败: {}", e.getMessage());
            throw new RuntimeException("升级会员失败: " + e.getMessage());
        }
    }

    @GetMapping("/benefits")
    public ResponseEntity<List<BenefitDto>> getBenefits() {
        try {
            log.info("获取权益列表");
            List<BenefitDto> benefits = membershipService.getBenefits();
            return ResponseEntity.ok(benefits);
        } catch (Exception e) {
            log.error("获取权益列表失败: {}", e.getMessage());
            throw new RuntimeException("获取权益列表失败: " + e.getMessage());
        }
    }

    @GetMapping("/invoices")
    public ResponseEntity<PaginationDto<InvoiceDto>> getInvoices(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @CurrentUser User user) {
        try {
            log.info("获取发票列表: userId={}, page={}, size={}", user.getId(), page, size);

            Pageable pageable = PageRequest.of(page, size);
            PaginationDto<InvoiceDto> invoices = membershipService.getInvoices(user, pageable);
            return ResponseEntity.ok(invoices);
        } catch (Exception e) {
            log.error("获取发票列表失败: {}", e.getMessage());
            throw new RuntimeException("获取发票列表失败: " + e.getMessage());
        }
    }

    @GetMapping("/plans/{planId}/benefits")
    public ResponseEntity<List<BenefitDto>> getPlanBenefits(@PathVariable Long planId) {
        try {
            log.info("获取会员计划权益: planId={}", planId);
            List<BenefitDto> benefits = membershipService.getPlanBenefits(planId);
            return ResponseEntity.ok(benefits);
        } catch (Exception e) {
            log.error("获取会员计划权益失败: {}", e.getMessage());
            throw new RuntimeException("获取会员计划权益失败: " + e.getMessage());
        }
    }
}