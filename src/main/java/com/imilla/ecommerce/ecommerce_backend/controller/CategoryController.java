package com.imilla.ecommerce.ecommerce_backend.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.imilla.ecommerce.ecommerce_backend.dto.request.CategoryWithSubCategoriesRequestDTO;
import com.imilla.ecommerce.ecommerce_backend.dto.response.CategoryWithSubCategoriesResponseDTO;
import com.imilla.ecommerce.ecommerce_backend.service.CategoryService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

/**
 * CategoryController
 */
@RestController
@RequestMapping("/api/categories")
@RequiredArgsConstructor
public class CategoryController {

  private final CategoryService categoryService;

  @PostMapping
  public ResponseEntity<CategoryWithSubCategoriesResponseDTO> create(
      @Valid @RequestBody CategoryWithSubCategoriesRequestDTO request) {

    CategoryWithSubCategoriesResponseDTO response = categoryService.createWithSubCategories(request);
    return ResponseEntity
        .status(HttpStatus.CREATED)
        .body(response);
  }

  @GetMapping
  public ResponseEntity<List<CategoryWithSubCategoriesResponseDTO>> findAll() {

    List<CategoryWithSubCategoriesResponseDTO> response = categoryService.findAll();

    return ResponseEntity.ok(response);
  }

  @GetMapping("/{id}")
  public ResponseEntity<CategoryWithSubCategoriesResponseDTO> findById(
      @PathVariable Integer id) {

    CategoryWithSubCategoriesResponseDTO response = categoryService.findById(id);

    return ResponseEntity.ok(response);
  }

  @PutMapping("/{id}")
  public ResponseEntity<CategoryWithSubCategoriesResponseDTO> update(
      @PathVariable Integer id,
      @Valid @RequestBody CategoryWithSubCategoriesRequestDTO request) {

    CategoryWithSubCategoriesResponseDTO response = categoryService.update(id, request);

    return ResponseEntity.ok(response);
  }

  @DeleteMapping("/{id}")
  public ResponseEntity<Void> delete(
      @PathVariable Integer id) {

    categoryService.delete(id);

    return ResponseEntity.noContent().build();
  }

}
