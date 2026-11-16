package com.imilla.ecommerce.ecommerce_backend.dto.response;

import java.math.BigDecimal;
import java.util.List;

/**
 * Datos completos de un producto para la vista de detalle.
 *
 * @param id          identificador del producto
 * @param name        nombre del producto
 * @param description descripcion del producto
 * @param price       precio unitario
 * @param category    categoria a la que pertenece
 * @param subCategory subcategoria a la que pertenece, puede ser {@code null}
 * @param variants    variantes disponibles del producto
 * @param images      imagenes del producto, sin contenido binario
 */
public record ProductDetailsResponseDTO(
        Integer id,
        String name,
        String description,
        BigDecimal price,
        CategoryInfo category,
        SubCategoryInfo subCategory,
        List<ProductVariantResponseDTO> variants,
        List<ProductImageDTO> images
) {
    public record CategoryInfo(
            Integer id,
            String name
    ){}
    public record SubCategoryInfo(
            Integer id,
            String name
    ){}
}
