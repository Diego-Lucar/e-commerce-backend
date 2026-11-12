package com.imilla.ecommerce.ecommerce_backend.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.imilla.ecommerce.ecommerce_backend.dto.request.BannerRequestDTO;
import com.imilla.ecommerce.ecommerce_backend.dto.response.BannerResponseDTO;
import com.imilla.ecommerce.ecommerce_backend.service.BannerService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/banners")
public class BannerController {

  private final BannerService bannerService;

  public BannerController(BannerService bannerService) {
    this.bannerService = bannerService;
  }

  @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
  public ResponseEntity<BannerResponseDTO> create(@Valid @ModelAttribute BannerRequestDTO request) {
    BannerResponseDTO response = bannerService.upload(request);
    return ResponseEntity.status(HttpStatus.CREATED).body(response);
  }


  //@PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
  /*public ResponseEntity<BannerResponseDTO> create(@Valid @ModelAttribute BannerRequestDTO request) {
    BannerResponseDTO response = bannerService.create(request);
    return ResponseEntity.status(HttpStatus.CREATED).body(response);
  }*/

  @GetMapping
  public ResponseEntity<List<BannerResponseDTO>> getAll() {
    List<BannerResponseDTO> response = bannerService.getAll();
    return ResponseEntity.ok(response);
  }

  @GetMapping("/{id}")
  public ResponseEntity<BannerResponseDTO> getById(@PathVariable() Integer id) {
    BannerResponseDTO response = bannerService.getById(id);
    return ResponseEntity.ok(response);
  }

  @PutMapping(value = "/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
  public ResponseEntity<BannerResponseDTO> update(@PathVariable() Integer id,
      @Valid @ModelAttribute BannerRequestDTO request) {
    BannerResponseDTO response = bannerService.update(id, request);
    return ResponseEntity.ok(response);
  }

  @PatchMapping("/{id}/active")
  public ResponseEntity<BannerResponseDTO> updateActive(@PathVariable("id") Integer id,
      @RequestParam("active") boolean active) {
    BannerResponseDTO response = bannerService.updateActive(id, active);
    return ResponseEntity.ok(response);
  }

  @DeleteMapping("/{id}")
  public ResponseEntity<Void> delete(@PathVariable() Integer id) {
    bannerService.delete(id);
    return ResponseEntity.noContent().build();
  }
}
