package com.imilla.ecommerce.ecommerce_backend.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record SubCategoryRequestDTO(

    @NotBlank (message="El nombre es obligatorio")
    @NotNull (message="El nombre no puede ser nulo")
    String name
) {
}
