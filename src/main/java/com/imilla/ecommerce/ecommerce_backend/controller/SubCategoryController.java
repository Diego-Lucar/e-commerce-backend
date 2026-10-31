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

import com.imilla.ecommerce.ecommerce_backend.dto.request.SubCategoryRequestDTO;
import com.imilla.ecommerce.ecommerce_backend.dto.response.SubCategoryResponseDTO;
import com.imilla.ecommerce.ecommerce_backend.service.SubCategoryService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/categories/{categoryId}/subcategories")
@RequiredArgsConstructor
public class SubCategoryController {

  private final SubCategoryService subCategoryService;

  @GetMapping
  public ResponseEntity<List<SubCategoryResponseDTO>> findByCategoryId(@PathVariable Integer categoryId) {
    List<SubCategoryResponseDTO> response = subCategoryService.findByCategoryId(categoryId);
    return ResponseEntity.ok(response);
  }

  @PostMapping
  public ResponseEntity<SubCategoryResponseDTO> create(@PathVariable Integer categoryId,
      @Valid @RequestBody SubCategoryRequestDTO request) {
    SubCategoryResponseDTO response = subCategoryService.create(categoryId, request);
    return ResponseEntity.status(HttpStatus.CREATED).body(response);
  }

  @PutMapping("/{subCategoryId}")
  public ResponseEntity<SubCategoryResponseDTO> update(@PathVariable Integer categoryId,
      @PathVariable Integer subCategoryId, @Valid @RequestBody SubCategoryRequestDTO request) {
    var response = subCategoryService.update(categoryId, subCategoryId, request);
    return ResponseEntity.ok(response);
  }

  @DeleteMapping("/{subCategoryId}")
  public ResponseEntity<Void> delete(
      @PathVariable Integer categoryId,
      @PathVariable Integer subCategoryId) {
    subCategoryService.delete(categoryId, subCategoryId);
    return ResponseEntity.noContent().build();
  }
}