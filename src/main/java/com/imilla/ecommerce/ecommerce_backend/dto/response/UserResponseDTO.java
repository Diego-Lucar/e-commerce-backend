package com.imilla.ecommerce.ecommerce_backend.dto.response;

import com.imilla.ecommerce.ecommerce_backend.entity.Role;


public record UserResponseDTO(
        Integer id,
        String name,
        String lastName,
        String email,
        String phone,
        Role role) {
}
