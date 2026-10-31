package com.imilla.ecommerce.ecommerce_backend.dto.request;

import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

/**
 * Datos necesarios para crear un pedido.
 *
 * <p>
 * El total y los snapshots (nombre de producto, precio, direccion) los
 * calcula el backend; el cliente solo envia la direccion elegida y las
 * variantes con su cantidad.
 * </p>
 *
 * @param addressId identificador de la direccion de envio del usuario
 * @param orderItems variantes solicitadas con su cantidad
 */
public record OrderCreateRequestDTO(
        @NotNull(message = "La direccion es requerida") @Positive Integer addressId,
        @NotEmpty(message = "El pedido debe tener al menos un item") @Valid List<OrderItemRequestDTO> orderItems) {
}
