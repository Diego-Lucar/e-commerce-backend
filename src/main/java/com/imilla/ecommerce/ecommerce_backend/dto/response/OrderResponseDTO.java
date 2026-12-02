package com.imilla.ecommerce.ecommerce_backend.dto.response;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import com.imilla.ecommerce.ecommerce_backend.entity.OrderStatus;

/**
 * Representacion completa de un pedido para la vista de cliente y de
 * administracion.
 *
 * <p>
 * Los datos de cliente, entrega e items salen resueltos desde los snapshots
 * guardados al crear el pedido, por lo que no requieren joins adicionales.
 * </p>
 *
 * @param id          identificador del pedido
 * @param orderNumber numero legible del pedido, por ejemplo {@code ORD-2026-0012}
 * @param status      estado actual del pedido
 * @param total       monto total congelado al momento del pedido
 * @param createdAt   fecha de creacion
 * @param expiresAt   fecha limite antes de la cual el admin debe gestionarlo
 * @param customer    datos del cliente congelados al momento del pedido
 * @param delivery    direccion de entrega congelada al momento del pedido
 * @param items       items del pedido
 * @param whatsappUrl enlace de WhatsApp ya armado con el resumen del pedido
 */
public record OrderResponseDTO(
        Integer id,
        String orderNumber,
        OrderStatus status,
        BigDecimal total,
        LocalDateTime createdAt,
        LocalDateTime expiresAt,
        LocalDateTime completedAt,
        CustomerInfo customer,
        DeliveryInfo delivery,
        List<OrderItemResponseDTO> items,
        String whatsappUrl) {

    /**
     * Datos del cliente congelados al momento del pedido.
     *
     * @param name  nombre completo
     * @param phone telefono de contacto
     * @param email correo electronico
     */
    public record CustomerInfo(String name, String phone, String email) {
    }

    /**
     * Direccion de entrega congelada al momento del pedido.
     *
     * @param street     calle y numero
     * @param district   distrito
     * @param province   provincia
     * @param department departamento
     */
    public record DeliveryInfo(String street, String district, String province, String department) {
    }
}
