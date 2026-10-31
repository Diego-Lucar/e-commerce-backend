package com.imilla.ecommerce.ecommerce_backend.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record RegisterRequestDto(
    @NotBlank String name,
    @NotBlank String lastName,
    @NotBlank  @Email String email,
    @NotBlank @Size (min = 6 , max = 100) String password,
    @NotBlank
    @Size(max = 9, message = "El telefono no puede superar 9 caracteres")
    @Pattern(regexp = "^9[0-9]{8}$", message = "El telefono debe tener 9 digitos y comenzar con 9")
    String phone
) {
    
}
