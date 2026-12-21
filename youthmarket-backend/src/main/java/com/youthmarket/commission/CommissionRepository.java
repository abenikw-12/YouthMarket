package com.youthmarket.commission;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.UUID;

public interface CommissionRepository extends JpaRepository<Commission, UUID> {
    List<Commission> findBySellerIdOrderByCreatedAtDesc(UUID sellerId);
    boolean existsBySellerOrderId(UUID sellerOrderId);
}
