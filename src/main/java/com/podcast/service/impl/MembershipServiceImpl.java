// backend/src/main/java/com/podcast/service/impl/MembershipServiceImpl.java
package com.podcast.service.impl;

import com.podcast.dto.*;
import com.podcast.model.*;
import com.podcast.repository.*;
import com.podcast.service.MembershipService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class MembershipServiceImpl implements MembershipService {

    private final MembershipPlanRepository membershipPlanRepository;
    private final BenefitRepository benefitRepository;
    private final PlanBenefitRepository planBenefitRepository;
    private final UserMembershipRepository userMembershipRepository;
    private final PaymentOrderRepository paymentOrderRepository;
    private final UserRepository userRepository;

    @Override
    @Transactional(readOnly = true)
    public List<MembershipPlanDto> getPlans() {
        log.info("获取会员计划列表");

        List<MembershipPlan> plans = membershipPlanRepository.findAllActive();

        return plans.stream()
                .map(this::convertToPlanDto)
                .collect(Collectors.toList());
    }

    @Override
    public UpgradeResultDto upgradeMembership(User user, UpgradeRequestDto request) {
        log.info("用户升级会员: userId={}, planId={}", user.getId(), request.getPlanId());

        // 验证会员计划
        MembershipPlan plan = membershipPlanRepository.findById(request.getPlanId())
                .orElseThrow(() -> new RuntimeException("会员计划不存在"));

        if (!plan.getActive()) {
            throw new RuntimeException("该会员计划已停用");
        }

        // 创建支付订单
        String orderId = "ORDER_" + UUID.randomUUID().toString().replace("-", "").toUpperCase();

        PaymentOrder paymentOrder = PaymentOrder.builder()
                .orderId(orderId)
                .user(user)
                .plan(plan)
                .amount(plan.getPrice())
                .paymentMethod(request.getPaymentMethod())
                .status("pending")
                .returnUrl(request.getReturnUrl())
                .cancelUrl(request.getCancelUrl())
                .build();

        paymentOrder = paymentOrderRepository.save(paymentOrder);

        // 生成模拟支付链接（实际项目中需要对接支付平台）
        String paymentUrl = generatePaymentUrl(paymentOrder, request);

        log.info("支付订单创建成功: orderId={}", orderId);

        return UpgradeResultDto.builder()
                .orderId(orderId)
                .paymentUrl(paymentUrl)
                .paymentMethod(request.getPaymentMethod())
                .status("pending")
                .message("订单创建成功，请完成支付")
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public MembershipStatusDto getMembershipStatus(User user) {
        log.info("获取用户会员状态: userId={}", user.getId());

        // 获取用户当前会员信息
        UserMembership userMembership = userMembershipRepository
                .findActiveMembershipByUserId(user.getId(), LocalDateTime.now())
                .orElse(null);

        MembershipPlanDto currentPlan = null;
        LocalDateTime expiryDate = null;
        Boolean isActive = false;
        Integer daysRemaining = 0;

        if (userMembership != null) {
            currentPlan = convertToPlanDto(userMembership.getPlan());
            expiryDate = userMembership.getExpiryDate();
            isActive = userMembership.getActive();

            if (expiryDate != null) {
                daysRemaining = (int) java.time.Duration.between(LocalDateTime.now(), expiryDate).toDays();
            }
        }

        // 获取用户权益
        List<BenefitDto> benefits = getUserBenefits(user);

        return MembershipStatusDto.builder()
                .userId(user.getId())
                .currentPlan(currentPlan)
                .expiryDate(expiryDate)
                .isActive(isActive)
                .benefits(benefits)
                .daysRemaining(daysRemaining)
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public List<BenefitDto> getBenefits() {
        log.info("获取所有权益列表");

        List<Benefit> benefits = benefitRepository.findByActiveTrue();

        return benefits.stream()
                .map(this::convertToBenefitDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public PaginationDto<InvoiceDto> getInvoices(User user, Pageable pageable) {
        log.info("获取用户发票列表: userId={}", user.getId());

        Page<PaymentOrder> orderPage = paymentOrderRepository.findByUserId(user.getId(), pageable);

        List<InvoiceDto> invoiceDtos = orderPage.getContent().stream()
                .map(this::convertToInvoiceDto)
                .collect(Collectors.toList());

        return PaginationDto.<InvoiceDto>builder()
                .content(invoiceDtos)
                .page(orderPage.getNumber())
                .size(orderPage.getSize())
                .totalElements(orderPage.getTotalElements())
                .totalPages(orderPage.getTotalPages())
                .first(orderPage.isFirst())
                .last(orderPage.isLast())
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public boolean checkPermission(User user, String permission) {
        // 简单的权限检查逻辑
        UserMembership userMembership = userMembershipRepository
                .findActiveMembershipByUserId(user.getId(), LocalDateTime.now())
                .orElse(null);

        if (userMembership == null) {
            // 免费用户权限
            return checkFreeUserPermission(permission);
        }

        // 根据会员等级检查权限
        String planCode = userMembership.getPlan().getCode();
        return checkPlanPermission(planCode, permission);
    }

    @Override
    @Transactional(readOnly = true)
    public List<BenefitDto> getPlanBenefits(Long planId) {
        log.info("获取会员计划权益: planId={}", planId);

        List<Benefit> benefits = benefitRepository.findBenefitsByPlanId(planId);

        return benefits.stream()
                .map(this::convertToBenefitDto)
                .collect(Collectors.toList());
    }

    // 私有方法
    private String generatePaymentUrl(PaymentOrder order, UpgradeRequestDto request) {
        // 模拟支付链接生成
        // 实际项目中需要对接支付宝、微信支付等
        return "http://localhost:8080/payment/" + order.getOrderId();
    }

    private List<BenefitDto> getUserBenefits(User user) {
        UserMembership userMembership = userMembershipRepository
                .findActiveMembershipByUserId(user.getId(), LocalDateTime.now())
                .orElse(null);

        if (userMembership != null) {
            return getPlanBenefits(userMembership.getPlan().getId());
        }

        // 免费用户权益
        return getFreeUserBenefits();
    }

    private List<BenefitDto> getFreeUserBenefits() {
        // 返回免费用户权益
        return List.of(
                BenefitDto.builder().id(1L).name("基础播放").description("可播放基础内容").build(),
                BenefitDto.builder().id(2L).name("有限下载").description("每月可下载10个单集").build()
        );
    }

    private boolean checkFreeUserPermission(String permission) {
        // 免费用户权限
        switch (permission) {
            case "basic_play":
            case "limited_download":
                return true;
            default:
                return false;
        }
    }

    private boolean checkPlanPermission(String planCode, String permission) {
        // 根据会员计划代码检查权限
        switch (planCode) {
            case "BASIC":
                return checkBasicPlanPermission(permission);
            case "PREMIUM":
                return checkPremiumPlanPermission(permission);
            default:
                return checkFreeUserPermission(permission);
        }
    }

    private boolean checkBasicPlanPermission(String permission) {
        switch (permission) {
            case "basic_play":
            case "limited_download":
            case "ad_free":
                return true;
            default:
                return false;
        }
    }

    private boolean checkPremiumPlanPermission(String permission) {
        // 高级会员拥有所有权限
        return true;
    }

    private MembershipPlanDto convertToPlanDto(MembershipPlan plan) {
        return MembershipPlanDto.builder()
                .id(plan.getId())
                .name(plan.getName())
                .code(plan.getCode())
                .description(plan.getDescription())
                .price(plan.getPrice())
                .durationDays(plan.getDurationDays())
                .isActive(plan.getActive())
                .sortOrder(plan.getSortOrder())
                .createdAt(plan.getCreatedAt())
                .build();
    }

    private BenefitDto convertToBenefitDto(Benefit benefit) {
        return BenefitDto.builder()
                .id(benefit.getId())
                .name(benefit.getName())
                .description(benefit.getDescription())
                .icon(benefit.getIcon())
                .isActive(benefit.getActive())
                .createdAt(benefit.getCreatedAt())
                .build();
    }

    private InvoiceDto convertToInvoiceDto(PaymentOrder order) {
        return InvoiceDto.builder()
                .id(order.getId())
                .userId(order.getUser().getId())
                .orderId(order.getOrderId())
                .plan(convertToPlanDto(order.getPlan()))
                .amount(order.getAmount())
                .status(order.getStatus())
                .paymentMethod(order.getPaymentMethod())
                .paymentDate(order.getPaymentDate())
                .createdAt(order.getCreatedAt())
                .updatedAt(order.getUpdatedAt())
                .build();
    }
}