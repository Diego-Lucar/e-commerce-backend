package com.imilla.ecommerce.ecommerce_backend.dto.request;

import org.springframework.web.multipart.MultipartFile;

import jakarta.validation.constraints.NotNull;

public record BannerRequestDTO(
    @NotNull(message = "La imagen del banner es obligatoria") MultipartFile file) {
}
