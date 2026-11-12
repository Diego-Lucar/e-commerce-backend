package com.imilla.ecommerce.ecommerce_backend.dto.response;

import java.math.BigDecimal;
import java.util.List;

public record ProductResponseDTO(
    Integer id,
    String name,
    String description,
    BigDecimal price,
    subCategoryInfo subCategory,
    categoryInfo categoryInfo,
    List<String> images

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
