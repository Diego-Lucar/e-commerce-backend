package com.imilla.ecommerce.ecommerce_backend.dto.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record OrderItemRequestDTO(
        @NotNull @Positive Integer variantId,
        @NotNull @Positive @Max(20) Integer quantity
) {
}
