package com.imilla.ecommerce.ecommerce_backend.controller;

import java.util.List;

import com.imilla.ecommerce.ecommerce_backend.dto.response.ProductDetailsResponseDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.imilla.ecommerce.ecommerce_backend.dto.request.ProductRequestDTO;
import com.imilla.ecommerce.ecommerce_backend.dto.response.ProductResponseDTO;
import com.imilla.ecommerce.ecommerce_backend.service.ProductService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
public class ProductController {

  private final ProductService productService;

  // crea
  @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
  public ResponseEntity<ProductResponseDTO> create(
      @Valid @ModelAttribute ProductRequestDTO request) {
    ProductResponseDTO response = productService.create(request);
    return ResponseEntity.status(HttpStatus.CREATED).body(response); // 201
  }

  @GetMapping
  public ResponseEntity<List<ProductResponseDTO>> getAll(){
    List<ProductResponseDTO> response = productService.getAll();
    return  ResponseEntity.ok(response);
  }

  /*@GetMapping ("/pageable")
  public ResponseEntity<Page<ProductResponseDTO>> getAllWithPageable(@PageableDefault(
          page = 0 ,
          size = 5,
          sort = "name",
          direction = Sort.Direction.ASC
  ) Pageable pageable) {
    Page<ProductResponseDTO> response = productService.getAllWithPageable(pageable);
    return ResponseEntity.ok(response); // 200 OK
  }*/
  @GetMapping("/{productId}/detail")
  public ResponseEntity<ProductDetailsResponseDTO> getDetailById(@PathVariable Integer productId){
    ProductDetailsResponseDTO response = productService.getDetailById(productId);
    return ResponseEntity.ok(response);
  }

  @GetMapping("/{id}")
  public ResponseEntity<ProductResponseDTO> getById(@PathVariable Integer id) {
    ProductResponseDTO response = productService.getById(id);
    return ResponseEntity.ok(response); // 200 ok
  }

  @PutMapping(value = "/{id}", consumes =  MediaType.MULTIPART_FORM_DATA_VALUE)
  public ResponseEntity<ProductResponseDTO> update(@PathVariable Integer id,
      @Valid @ModelAttribute ProductRequestDTO request) {
    ProductResponseDTO response = productService.update(id, request);

    return ResponseEntity.ok(response);
  }

  @DeleteMapping("/{id}")
  public ResponseEntity<Void> delete(@PathVariable Integer id) {
    productService.delete(id);
    return ResponseEntity.noContent().build(); //204 no content

  }

}
