package com.youthmarket.store;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface StoreRepository extends JpaRepository<Store, UUID> {
    Optional<Store> findBySellerId(UUID sellerId);
    Optional<Store> findBySlug(String slug);
    List<Store> findByActiveTrue();
}
