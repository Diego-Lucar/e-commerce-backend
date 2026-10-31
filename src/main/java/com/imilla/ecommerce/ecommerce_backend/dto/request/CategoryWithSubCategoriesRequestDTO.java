package com.imilla.ecommerce.ecommerce_backend.dto.request;

import java.util.List;

import jakarta.validation.constraints.NotBlank;

public record CategoryWithSubCategoriesRequestDTO (
  @NotBlank (message= "El nombre es requerido")
  String name,
  List<SubCategoryRequestDTO> subCategories

){
}
