package com.imilla.ecommerce.ecommerce_backend.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;

import java.util.List;

public record OrderPreviewRequestDTO(
        @NotEmpty(message = "El carrito esta vacío")
        @Size(max = 20, message = "máximo 20 productos distintos")
        @Valid List<OrderItemRequestDTO> orderItems
) {
}
