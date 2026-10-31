package com.imilla.ecommerce.ecommerce_backend.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.imilla.ecommerce.ecommerce_backend.entity.ProductVariant;
import org.springframework.data.jpa.repository.Query;

public interface ProductVariantRepository extends JpaRepository<ProductVariant, Integer> {

    List<ProductVariant> findByProductId(Integer productId);

    Optional<ProductVariant> findByIdAndProductId(Integer id, Integer productId);

    boolean existsByProductIdAndColorIdAndSizeId(Integer productId, Integer colorId, Integer sizeId);

    boolean existsByProductIdAndColorIdAndSizeIdAndIdNot(
            Integer productId, Integer colorId, Integer sizeId, Integer id);

    @Query(
            "SELECT v FROM ProductVariant v WHERE v.product.id = :productId AND (v.stock - v.reservedStock) > 0"
    )
    List<ProductVariant> findAvailableByProduct(Integer productId);
}
