package com.imilla.ecommerce.ecommerce_backend.dto.response;

import com.imilla.ecommerce.ecommerce_backend.entity.SizeType;

public record SizeResponseDTO(
    Integer id,
    String name,
    SizeType type) {
}
