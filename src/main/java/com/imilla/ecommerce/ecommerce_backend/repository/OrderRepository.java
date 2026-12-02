package com.imilla.ecommerce.ecommerce_backend.repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import com.imilla.ecommerce.ecommerce_backend.dto.MetricsResponseDTO;
import org.springframework.data.jpa.repository.JpaRepository;

import com.imilla.ecommerce.ecommerce_backend.entity.Order;
import com.imilla.ecommerce.ecommerce_backend.entity.OrderStatus;
import org.springframework.data.jpa.repository.Query;

public interface OrderRepository extends JpaRepository<Order, Integer> {

    /**
     * Busca los pedidos de un usuario ordenados del mas reciente al mas antiguo.
     *
     * @param userId identificador del usuario propietario
     * @return lista de pedidos del usuario
     */
    List<Order> findByUserIdOrderByCreatedAtDesc(Integer userId);

    /**
     * Busca un pedido por su identificador validando que pertenezca al usuario indicado.
     *
     * @param id     identificador del pedido
     * @param userId identificador del usuario propietario
     * @return el pedido o {@code empty} si no existe o no pertenece al usuario
     */
    Optional<Order> findByIdAndUserId(Integer id, Integer userId);

    /**
     * Busca los pedidos que estan en uno de los estados indicados, del mas reciente
     * al mas antiguo.
     *
     * @param statuses estados a filtrar
     * @return lista de pedidos en esos estados
     */
    List<Order> findByStatusInOrderByCreatedAtDesc(List<OrderStatus> statuses);

    /**
     * Busca los pedidos con el estado indicado cuyo limite de gestion ya vencio.
     *
     * @param status   estado a filtrar
     * @param dateTime fecha limite: se devuelven los pedidos con {@code expiresAt} anterior
     * @return pedidos pendientes de marcar como expirados
     */
    List<Order> findByStatusAndExpiresAtBefore(OrderStatus status, LocalDateTime dateTime);

    @Query(value = "SELECT nextval('orden_seq')", nativeQuery = true)
    Long nextSequenceValue();

    @Query(value = """
                SELECT
                    COALESCE(SUM(o.total), 0) AS monto_total,
                    COUNT(*) AS numero_ventas
                FROM orders o
                WHERE o.status = 'TERMINADO'
            """, nativeQuery = true)
    MetricsResponseDTO.TotalSales getTotalSales();

    @Query(value = """
                SELECT
                    COUNT(*) FILTER (WHERE status = 'EN_PREPARACION') AS en_preparacion,
                    COUNT(*) FILTER (WHERE status = 'PENDIENTE') AS pendiente
                FROM orders
            """, nativeQuery = true)
    MetricsResponseDTO.TotalForStatus getTotalForStatus();

    @Query(value = """
                WITH ventas_terminadas AS (
                    SELECT oi.product_name, oi.quantity
                    FROM orders o
                    JOIN order_items oi ON oi.order_id = o.id
                    WHERE o.status = 'TERMINADO'
                ),
                total AS (
                    SELECT COALESCE(SUM(quantity), 0) AS total_productos
                    FROM ventas_terminadas
                ),
                producto_top AS (
                    SELECT product_name
                    FROM ventas_terminadas
                    GROUP BY product_name
                    ORDER BY SUM(quantity) DESC, product_name ASC
                    LIMIT 1
                )
                SELECT
                    total.total_productos,
                    producto_top.product_name AS producto_top
                FROM total
                LEFT JOIN producto_top ON TRUE
            """, nativeQuery = true)
    MetricsResponseDTO.SalesProducts getSalesProducts();

    @Query(value = """
                SELECT
                    ROUND(COALESCE(AVG(total), 0)::numeric, 2) AS ticket_promedio
                FROM orders
                WHERE status = 'TERMINADO'
            """, nativeQuery = true)
    MetricsResponseDTO.AverageTicket getAverageTicket();

    @Query(value = """
                SELECT
                    CAST(o.completed_at AS DATE) AS fecha,
                    COUNT(*) AS numero_ventas,
                    COALESCE(SUM(o.total), 0) AS monto_total_vendido
                FROM orders o
                WHERE o.status = 'TERMINADO'
                  AND o.completed_at IS NOT NULL
                GROUP BY CAST(o.completed_at AS DATE)
                ORDER BY fecha
            """, nativeQuery = true)
    List<MetricsResponseDTO.DailySales> getDailySales();

    @Query(value = """
                SELECT
                    oi.product_name AS nombre_producto,
                    SUM(oi.subtotal) AS monto_vendido
                FROM orders o
                JOIN order_items oi ON oi.order_id = o.id
                WHERE o.status = 'TERMINADO'
                GROUP BY oi.product_name
                ORDER BY
                    SUM(oi.quantity) DESC,
                    SUM(oi.subtotal) DESC,
                    oi.product_name ASC
                LIMIT 5
            """, nativeQuery = true)
    List<MetricsResponseDTO.MostSalesProducts> getMostSalesProducts();

    @Query(value = """
                WITH ventas_por_categoria AS (
                    SELECT
                        c.name AS categoria,
                        SUM(oi.subtotal) AS monto_vendido
                    FROM orders o
                    JOIN order_items oi ON oi.order_id = o.id
                    JOIN product_variant pv ON pv.id = oi.variant_id
                    JOIN products p ON p.id = pv.product_id
                    JOIN category c ON c.id = p.category_id
                    WHERE o.status = 'TERMINADO'
                    GROUP BY c.id, c.name
                )
                SELECT
                    categoria,
                    ROUND(
                        100.0 * monto_vendido / NULLIF(SUM(monto_vendido) OVER (), 0),
                        2
                    ) AS porcentaje_venta
                FROM ventas_por_categoria
                ORDER BY porcentaje_venta DESC
            """, nativeQuery = true)
    List<MetricsResponseDTO.SalesForCategory> getSalesForCategory();
}
