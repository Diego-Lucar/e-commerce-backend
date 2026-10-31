package com.imilla.ecommerce.ecommerce_backend.dto.request;

import com.imilla.ecommerce.ecommerce_backend.entity.Role;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record UserRequestDTO(
        @NotBlank(message = "El nombre es obligatorio") 
        @Size(max = 50, message = "El nombre no puede superar 50 caracteres") 
        String name,
        @NotBlank(message = "El apellido es obligatorio") 
        @Size(max = 50, message = "El apellido no puede superar 50 caracteres")
         String lastName,
        @NotBlank(message = "El email es obligatorio")
        @Email(message = "El email no tiene un formato valido")
        @Size(max = 100, message = "El email no puede superar 100 caracteres")
         String email,
        @NotBlank(message = "La contrasena es obligatoria") 
        @Size(min = 6, max = 100, message = "La contrasena debe tener entre 6 y 100 caracteres")
         String password,
        @NotBlank(message = "El telefono es obligatorio") 
        @Size(max = 9, message = "El telefono no puede superar 9 caracteres")
        @Pattern(regexp = "^9[0-9]{8}$", message = "El telefono debe tener 9 digitos y comenzar con 9")
         String phone,
        @NotNull(message = "El rol es requerido")
         Role role
        ) {
}
