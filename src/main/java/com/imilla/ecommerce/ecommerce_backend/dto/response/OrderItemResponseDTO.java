package com.imilla.ecommerce.ecommerce_backend.dto.response;

import java.math.BigDecimal;

/**
 * Detalle de un item dentro de un pedido, con los datos congelados al momento
 * de la compra.
 *
 * @param variantId identificador de la variante del producto
 * @param productName nombre del producto al momento del pedido
 * @param colorName nombre del color al momento del pedido
 * @param sizeName nombre de la talla al momento del pedido
 * @param unitPrice precio unitario congelado
 * @param quantity cantidad solicitada
 * @param subtotal precio unitario por cantidad
 */
public record OrderItemResponseDTO(
        Integer variantId,
        String productName,
        String colorName,
        String sizeName,
        BigDecimal unitPrice,
        Integer quantity,
        BigDecimal subtotal) {
}
