package com.imilla.ecommerce.ecommerce_backend.repository;

import java.util.List;

import com.imilla.ecommerce.ecommerce_backend.dto.SummaryResponseDTO;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import com.imilla.ecommerce.ecommerce_backend.entity.Product;
import org.springframework.data.jpa.repository.Query;

public interface ProductRepository extends JpaRepository<Product, Integer> {

    /**
     * Recupera el catalogo completo con sus imagenes y clasificacion ya cargadas.
     *
     * <p>
     * El {@code EntityGraph} evita el problema N+1: sin el, cada producto
     * dispararia una consulta adicional para {@code images} y dos mas para
     * {@code category} y {@code subCategory}.
     * </p>
     *
     * @return productos ordenados por nombre ascendente
     */
    @EntityGraph(attributePaths = {"images", "category", "subCategory"})
    List<Product> findAllByOrderByNameAsc();

    @Query(value = "SELECT COUNT(*) FROM products", nativeQuery = true)
    Long countProducts();
    @Query(value = "SELECT COUNT(*) FROM product_variant", nativeQuery = true)
    Long countVariants();

    @Query(value = """
                SELECT
                    p.name AS product_name,
                    SUM(oi.quantity) AS units_sold,
                    SUM(oi.subtotal) AS total_revenue
                FROM order_items oi
                JOIN orders o
                    ON o.id = oi.order_id
                JOIN product_variant pv
                    ON pv.id = oi.variant_id
                JOIN products p
                    ON p.id = pv.product_id
                WHERE o.status IN ('TERMINADO')
                GROUP BY p.id, p.name
                ORDER BY units_sold DESC, total_revenue DESC
            """, nativeQuery = true)
    List<SummaryResponseDTO.BestProductsSelling> getBestProductsSelling();
}
