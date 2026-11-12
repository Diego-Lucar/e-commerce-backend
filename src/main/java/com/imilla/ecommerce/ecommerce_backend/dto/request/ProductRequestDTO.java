package com.imilla.ecommerce.ecommerce_backend.dto.request;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.web.multipart.MultipartFile;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record ProductRequestDTO(
    @NotBlank(message = "El nombre es requerido") String name,
    @NotBlank(message = "La descripcion es requerida") String description,
    @NotNull(message = "El precio no puede estar vacio")
    @Positive(message = "El precio debe ser mayor a 0")
    BigDecimal price,
    @NotNull(message = "La categoria es requerida")
    @Positive(message = "El ID debe ser un numero positivo")
    Integer categoryId,
    @Positive(message = "El ID debe ser un numero positivo")
    Integer subCategoryId,
    @NotEmpty(message = "Debes adjuntar al menos una imagen")
    List<MultipartFile> images
) {
}
