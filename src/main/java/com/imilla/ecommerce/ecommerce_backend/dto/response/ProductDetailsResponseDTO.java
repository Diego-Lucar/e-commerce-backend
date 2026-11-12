package com.imilla.ecommerce.ecommerce_backend.dto.response;

import java.math.BigDecimal;
import java.util.List;

public record ProductDetailsResponseDTO(
        Integer id,
        String name,
        String description,
        BigDecimal price,
        CategoryInfo category,
        SubCategoryInfo subCategory,
        List<ProductVariantResponseDTO> variants,
        List<String> images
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
