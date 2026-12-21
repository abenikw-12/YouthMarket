package com.youthmarket.product;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.UUID;

public interface ProductRepository extends JpaRepository<Product, UUID> {
    List<Product> findByActiveTrue();
    List<Product> findByStoreIdAndActiveTrue(UUID storeId);
    List<Product> findByStoreId(UUID storeId);
    List<Product> findByCategoryIdAndActiveTrue(UUID categoryId);
    List<Product> findByActiveTrueAndNameContainingIgnoreCase(String query);
}
