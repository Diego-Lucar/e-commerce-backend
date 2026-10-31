package com.imilla.ecommerce.ecommerce_backend.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record ColorRequestDTO (
    @NotBlank (message = "El nombre es requerido")
    String name,
    @NotBlank (message = "El codigo hexadecimal es requerido")
    @Pattern (regexp = "^#([A-Fa-f0-9]{6})$", message = "El codigo hexadecimal debe tener el formato #RRGGBB")
    String codigoHex
){
}
