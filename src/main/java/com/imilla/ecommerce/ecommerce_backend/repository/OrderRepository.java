package com.imilla.ecommerce.ecommerce_backend.repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.imilla.ecommerce.ecommerce_backend.entity.Order;
import com.imilla.ecommerce.ecommerce_backend.entity.OrderStatus;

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
     * @param id identificador del pedido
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
     * @param status estado a filtrar
     * @param dateTime fecha limite: se devuelven los pedidos con {@code expiresAt} anterior
     * @return pedidos pendientes de marcar como expirados
     */
    List<Order> findByStatusAndExpiresAtBefore(OrderStatus status, LocalDateTime dateTime);

    /**
     * Verifica si un numero de pedido ya esta en uso.
     *
     * @param orderNumber numero de pedido a comprobar
     * @return {@code true} si el numero ya existe
     */
    boolean existsByOrderNumber(String orderNumber);
}
