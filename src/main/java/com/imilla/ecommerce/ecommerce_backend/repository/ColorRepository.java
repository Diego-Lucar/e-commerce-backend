package com.imilla.ecommerce.ecommerce_backend.repository;

import com.imilla.ecommerce.ecommerce_backend.dto.SummaryResponseDTO;
import org.springframework.data.jpa.repository.JpaRepository;

import com.imilla.ecommerce.ecommerce_backend.entity.Color;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;

public interface ColorRepository extends JpaRepository<Color, Integer> {

    @Query(value = "SELECT COUNT(*) FROM colors", nativeQuery = true)
    Long countColors();

    @Query(value = """
            SELECT name
            FROM colors
            ORDER BY id DESC
            LIMIT 1
            """, nativeQuery = true)
    String lastColorAdd();

    @Query(value = """
            SELECT
                c.name AS color_name,
                COUNT(pv.id) AS variant_count
            FROM colors c
            LEFT JOIN product_variant pv
                ON pv.color_id = c.id
            GROUP BY c.id, c.name
            ORDER BY variant_count DESC
            LIMIT 1;
            """, nativeQuery = true)
    Optional<SummaryResponseDTO.MostUsageColor> getMostUsageColor();
}