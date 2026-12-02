package com.imilla.ecommerce.ecommerce_backend.repository;

import com.imilla.ecommerce.ecommerce_backend.dto.SummaryResponseDTO;
import org.springframework.data.jpa.repository.JpaRepository;

import com.imilla.ecommerce.ecommerce_backend.entity.Size;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface SizeRepository extends JpaRepository<Size, Integer> {

    @Query(value = """
    SELECT
        s.name AS size_name,
        SUM(oi.quantity) AS units_sold
    FROM order_items oi
    JOIN orders o
        ON o.id = oi.order_id
    JOIN product_variant pv
        ON pv.id = oi.variant_id
    JOIN talla s
        ON s.id = pv.talla_id
    WHERE o.status = 'TERMINADO'
    GROUP BY s.id, s.name
    ORDER BY units_sold DESC
    LIMIT 1;
""", nativeQuery = true)
    SummaryResponseDTO.MostSizeSelling getMostSizeSelling();

    @Query(value = """
    SELECT
        type AS size_type,
        COUNT(*) AS total_sizes
    FROM talla
    GROUP BY type
    ORDER BY total_sizes DESC;
""", nativeQuery = true)
    List<SummaryResponseDTO.SizesForType> getSizesForType();
}
