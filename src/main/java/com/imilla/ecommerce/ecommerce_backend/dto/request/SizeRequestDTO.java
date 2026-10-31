package com.imilla.ecommerce.ecommerce_backend.dto.request;

import com.imilla.ecommerce.ecommerce_backend.entity.SizeType;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record SizeRequestDTO(
    @NotBlank(message = "El nombre es requerido") String name,
    @NotNull(message = "Tipo obligatorio") SizeType type) {
}
