package com.imilla.ecommerce.ecommerce_backend.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record AddressRequestDTO(
        @NotBlank(message = "Campo requerido")
        @Size(max = 30, message = "El campo no puede tener mas de 30 caracteres")
        String province,
        @NotBlank(message = "Campo requerido")
        @Size(max = 30, message = "El campo no puede tener mas de 30 caracteres")
        String department,
        @NotBlank(message = "Campo requerido")
        @Size(max = 30, message = "El campo no puede tener mas de 30 caracteres")
        String district,
        @NotBlank(message = "Campo requerido")
        @Size(max = 150, message = "El campo no puede tener mas de 150 caracteres")
        String streetAddress) {
}
