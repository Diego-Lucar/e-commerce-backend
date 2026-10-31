package com.imilla.ecommerce.ecommerce_backend.service;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.imilla.ecommerce.ecommerce_backend.dto.request.CategoryWithSubCategoriesRequestDTO;
import com.imilla.ecommerce.ecommerce_backend.dto.response.CategoryWithSubCategoriesResponseDTO;
import com.imilla.ecommerce.ecommerce_backend.dto.response.SubCategoryResponseDTO;
import com.imilla.ecommerce.ecommerce_backend.entity.Category;
import com.imilla.ecommerce.ecommerce_backend.entity.SubCategory;
import com.imilla.ecommerce.ecommerce_backend.exception.ResourceNotFoundException;
import com.imilla.ecommerce.ecommerce_backend.repository.CategoryRepository;

import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class CategoryService {

  private final CategoryRepository categoryRepository;

  @Transactional
  public CategoryWithSubCategoriesResponseDTO createWithSubCategories(
      CategoryWithSubCategoriesRequestDTO request) {

    var category = new Category();

    category.setName(request.name().trim());

    List<SubCategory> subCategories = request.subCategories() == null
        ? new java.util.ArrayList<>()
        : request.subCategories().stream()
            .map(item -> {
              SubCategory sub = new SubCategory();
              sub.setName(item.name().trim());
              sub.setCategory(category);
              return sub;
            })
            .collect(Collectors.toList());

    category.setSubCategories(subCategories);

    return toDetailedResponse(
        categoryRepository.save(category));
  }

  @Transactional(readOnly = true)
  public List<CategoryWithSubCategoriesResponseDTO> findAll() {

    return categoryRepository.findAll()
        .stream()
        .map(this::toDetailedResponse)
        .toList();
  }

  @Transactional(readOnly = true)
  public CategoryWithSubCategoriesResponseDTO findById(Integer id) {

    Category category = categoryRepository.findById(id)
        .orElseThrow(() -> new ResourceNotFoundException("Categoría no encontrada"));

    return toDetailedResponse(category);
  }

  @Transactional
  public CategoryWithSubCategoriesResponseDTO update(
      Integer id,
      CategoryWithSubCategoriesRequestDTO request) {

    Category category = categoryRepository.findById(id)
        .orElseThrow(() -> new ResourceNotFoundException("Categoría no encontrada"));

    category.setName(request.name().trim());

    return toDetailedResponse(categoryRepository.save(category));
  }

  @Transactional
  public void delete(Integer id) {

    var category = categoryRepository.findById(id)
        .orElseThrow(() -> new ResourceNotFoundException("Categoría no encontrada"));

    categoryRepository.delete(category);
  }

  /**
   * Convierte una entidad Category a su DTO detallado con subcategorías.
   *
   * @param category entidad a convertir
   * @return DTO de respuesta con subcategorías
   */
  private CategoryWithSubCategoriesResponseDTO toDetailedResponse(
      Category category) {
    if (category == null) {
      return null;
    }

    return new CategoryWithSubCategoriesResponseDTO(
        category.getId(),
        category.getName(),
        category.getSubCategories() == null ? java.util.Collections.emptyList()
            : category.getSubCategories()
                .stream()
                .map(s -> new SubCategoryResponseDTO(
                    s.getId(),
                    s.getName()))
                .toList());
  }
}
