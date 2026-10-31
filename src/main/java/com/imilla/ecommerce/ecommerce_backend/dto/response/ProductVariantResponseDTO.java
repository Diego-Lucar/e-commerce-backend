package com.imilla.ecommerce.ecommerce_backend.dto.response;

import com.imilla.ecommerce.ecommerce_backend.entity.SizeType;

public record ProductVariantResponseDTO(
        Integer id,
        Integer productId,
        ColorInfo color,
        SizeInfo size,
        Integer stock,
        Integer minStock) {

    public record ColorInfo(Integer id, String name, String codigoHex) {
    }

    public record SizeInfo(Integer id, String name, SizeType type) {
    }

}
