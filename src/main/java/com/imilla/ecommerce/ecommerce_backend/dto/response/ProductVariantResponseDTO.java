package com.imilla.ecommerce.ecommerce_backend.dto.response;

import com.imilla.ecommerce.ecommerce_backend.entity.SizeType;

/**
 * Representacion publica de una variante de producto.
 *
 * @param id             identificador de la variante
 * @param productId      identificador del producto al que pertenece
 * @param color          color de la variante
 * @param size           talla de la variante
 * @param stock          unidades fisicas totales
 * @param availableStock unidades disponibles para vender, es decir {@code stock - reservedStock}
 * @param minStock       umbral minimo de stock para alertas
 */
public record ProductVariantResponseDTO(
        Integer id,
        Integer productId,
        ColorInfo color,
        SizeInfo size,
        Integer stock,
        Integer availableStock,
        Integer minStock) {

    /**
     * Datos del color de la variante.
     *
     * @param id        identificador del color
     * @param name      nombre del color
     * @param codigoHex codigo hexadecimal del color
     */
    public record ColorInfo(Integer id, String name, String codigoHex) {
    }

    /**
     * Datos de la talla de la variante.
     *
     * @param id   identificador de la talla
     * @param name nombre de la talla
     * @param type tipo de talla
     */
    public record SizeInfo(Integer id, String name, SizeType type) {
    }

}
