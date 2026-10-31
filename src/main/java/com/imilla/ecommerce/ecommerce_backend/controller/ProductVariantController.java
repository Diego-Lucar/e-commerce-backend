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

import com.imilla.ecommerce.ecommerce_backend.dto.request.ProductVariantRequestDTO;
import com.imilla.ecommerce.ecommerce_backend.dto.response.ProductVariantResponseDTO;
import com.imilla.ecommerce.ecommerce_backend.service.ProductVariantService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/products/{productId}/variants")
@RequiredArgsConstructor
public class ProductVariantController {

  private final ProductVariantService productVariantService;

  @PostMapping
  public ResponseEntity<ProductVariantResponseDTO> create(@PathVariable Integer productId,
      @Valid @RequestBody ProductVariantRequestDTO request) {
    ProductVariantResponseDTO response = productVariantService.create(productId, request);
    return ResponseEntity.status(HttpStatus.CREATED).body(response);
  }

  @GetMapping
  public ResponseEntity<List<ProductVariantResponseDTO>> getAllVariants(@PathVariable Integer productId) {
    List<ProductVariantResponseDTO> variants = productVariantService.getAllVariants(productId);
    return ResponseEntity.ok(variants);
  }

  @GetMapping("/{variantId}")
  public ResponseEntity<ProductVariantResponseDTO> getVariantById(@PathVariable Integer productId,
      @PathVariable Integer variantId) {
    ProductVariantResponseDTO variant = productVariantService.getVariantId(productId, variantId);
    return ResponseEntity.ok(variant);
  }

  @PutMapping("/{variantId}")
  public ResponseEntity<ProductVariantResponseDTO> update(@PathVariable Integer productId,
      @PathVariable Integer variantId, @Valid @RequestBody ProductVariantRequestDTO request) {
    ProductVariantResponseDTO updateVariant = productVariantService.update(productId, variantId, request);
    return ResponseEntity.ok(updateVariant);
  }

  @DeleteMapping("/{variantId}")
  public ResponseEntity<Void> delete(@PathVariable Integer productId, @PathVariable Integer variantId) {
    productVariantService.deleteVariant(productId, variantId);
    return ResponseEntity.noContent().build();
  }
}
