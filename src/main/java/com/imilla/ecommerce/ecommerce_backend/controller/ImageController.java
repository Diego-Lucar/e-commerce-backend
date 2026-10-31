package com.imilla.ecommerce.ecommerce_backend.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.imilla.ecommerce.ecommerce_backend.dto.request.ImageRequestDTO;
import com.imilla.ecommerce.ecommerce_backend.dto.response.ImageResponseDTO;
import com.imilla.ecommerce.ecommerce_backend.service.ImageService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/images")
public class ImageController {

  private final ImageService imageService;

  public ImageController(ImageService imageService) {
    this.imageService = imageService;
  }

  @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
  public ResponseEntity<ImageResponseDTO> create(@Valid @ModelAttribute ImageRequestDTO request) {
    ImageResponseDTO response = imageService.create(request);
    return ResponseEntity.status(HttpStatus.CREATED).body(response);
  }

  @GetMapping
  public ResponseEntity<List<ImageResponseDTO>> getAll() {
    List<ImageResponseDTO> response = imageService.getAll();
    return ResponseEntity.ok(response);
  }

  @GetMapping("/{id}")
  public ResponseEntity<ImageResponseDTO> getById(@PathVariable() Integer id) {
    ImageResponseDTO response = imageService.getById(id);
    return ResponseEntity.ok(response);
  }

  @PutMapping(value = "/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
  public ResponseEntity<ImageResponseDTO> update(@PathVariable() Integer id,
      @Valid @ModelAttribute ImageRequestDTO request) {
    ImageResponseDTO response = imageService.update(id, request);
    return ResponseEntity.ok(response);
  }
  @DeleteMapping("/{id}")
  public ResponseEntity<Void> delete(@PathVariable() Integer id) {
    imageService.delete(id);
    return ResponseEntity.noContent().build();
  }
}
