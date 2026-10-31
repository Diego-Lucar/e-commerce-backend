package com.imilla.ecommerce.ecommerce_backend.dto.request;

import org.springframework.web.multipart.MultipartFile;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record ImageRequestDTO(
    @NotNull(message = "El archivo de imagen es obligatorio") MultipartFile file,
    @NotNull(message = "El producto es obligatorio") @Positive(message = "El identificador del producto debe ser positivo") Integer productId) {

}
