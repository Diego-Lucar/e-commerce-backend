package com.imilla.ecommerce.ecommerce_backend.dto.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

public record ProductVariantRequestDTO(
    @NotNull(message = "El color es requerido") Integer colorId,
    @NotNull(message = "La talla es requerida") Integer sizeId,
    @NotNull(message = "El stock es requerido") @PositiveOrZero Integer stock,
    @NotNull(message = "El stock minimo es requerido") @PositiveOrZero Integer minStock) {
}
