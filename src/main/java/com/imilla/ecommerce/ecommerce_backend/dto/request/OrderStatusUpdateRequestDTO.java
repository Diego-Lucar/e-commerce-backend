package com.imilla.ecommerce.ecommerce_backend.dto.request;

import com.imilla.ecommerce.ecommerce_backend.entity.OrderStatus;

import jakarta.validation.constraints.NotNull;

/**
 * Datos para cambiar el estado de un pedido desde el panel de administracion.
 *
 * @param status nuevo estado del pedido
 */
public record OrderStatusUpdateRequestDTO(
        @NotNull(message = "El estado es requerido") OrderStatus status) {
}
