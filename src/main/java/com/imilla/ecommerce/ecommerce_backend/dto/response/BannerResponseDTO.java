package com.imilla.ecommerce.ecommerce_backend.dto.response;

public record BannerResponseDTO(
    Integer id,
    String banner,
    String mobileBanner,
    String contentType,
    boolean active) {
}