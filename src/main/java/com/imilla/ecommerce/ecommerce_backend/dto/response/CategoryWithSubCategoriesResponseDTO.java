package com.imilla.ecommerce.ecommerce_backend.dto.response;

import java.util.List;

public record CategoryWithSubCategoriesResponseDTO(
  Integer id,
  String name,
  List<SubCategoryResponseDTO> subCategories
) {

}
