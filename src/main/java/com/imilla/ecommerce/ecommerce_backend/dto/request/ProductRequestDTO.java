package com.imilla.ecommerce.ecommerce_backend.dto.request;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.web.multipart.MultipartFile;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

/**
 * Datos recibidos para crear o actualizar un producto.
 *
 * <p>
 * {@code images} es obligatorio al crear (se valida en {@code ProductService})
 * y opcional al actualizar: si llega vacio se conservan las imagenes actuales,
 * si llega con archivos se reemplazan todas.
 * </p>
 *
 * @param name          nombre del producto
 * @param description   descripcion del producto
 * @param price         precio unitario, mayor que cero
 * @param categoryId    identificador de la categoria
 * @param subCategoryId identificador de la subcategoria, opcional
 * @param images        archivos de imagen del producto
 */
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
    List<MultipartFile> images
) {
}
