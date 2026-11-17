package com.imilla.ecommerce.ecommerce_backend.dto.response;

import java.math.BigDecimal;
import java.util.List;

/**
 * Datos publicos de un producto para el listado del catalogo.
 *
 * @param id           identificador del producto
 * @param name         nombre del producto
 * @param description  descripcion del producto
 * @param price        precio unitario
 * @param subCategory  subcategoria a la que pertenece, puede ser {@code null}
 * @param categoryInfo categoria a la que pertenece
 * @param images       imagenes del producto, sin contenido binario
 */
public record ProductResponseDTO(
    Integer id,
    String name,
    String description,
    BigDecimal price,
    subCategoryInfo subCategory,
    categoryInfo categoryInfo,
    List<ProductImageDTO> images

) {
    public record subCategoryInfo(
        Integer id,
        String name
    ) {
    }
    public record categoryInfo(
        Integer id,
        String name
    ){}
}
