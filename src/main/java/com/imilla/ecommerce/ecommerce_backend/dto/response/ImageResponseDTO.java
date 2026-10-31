package com.imilla.ecommerce.ecommerce_backend.dto.response;

public record ImageResponseDTO(
    Integer id,
    String base64,
    String contentType,
    Integer productId) {
}
