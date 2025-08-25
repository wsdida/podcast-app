// backend/src/main/java/com/podcast/repository/PaymentOrderRepository.java
package com.podcast.repository;

import com.podcast.model.PaymentOrder;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface PaymentOrderRepository extends JpaRepository<PaymentOrder, Long> {
    Page<PaymentOrder> findByUserId(Long userId, Pageable pageable);
}