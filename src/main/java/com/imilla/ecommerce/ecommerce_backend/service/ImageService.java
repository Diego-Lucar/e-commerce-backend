package com.imilla.ecommerce.ecommerce_backend.service;

import java.io.IOException;
import java.util.Base64;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import com.imilla.ecommerce.ecommerce_backend.dto.request.ImageRequestDTO;
import com.imilla.ecommerce.ecommerce_backend.dto.response.ImageResponseDTO;
import com.imilla.ecommerce.ecommerce_backend.entity.Image;
import com.imilla.ecommerce.ecommerce_backend.entity.Product;
import com.imilla.ecommerce.ecommerce_backend.exception.ResourceNotFoundException;
import com.imilla.ecommerce.ecommerce_backend.repository.ImageRepository;
import com.imilla.ecommerce.ecommerce_backend.repository.ProductRepository;

@Service
public class ImageService {

  private final ImageRepository imageRepository;
  private final ProductRepository productRepository;

  public ImageService(ImageRepository imageRepository, ProductRepository productRepository) {
    this.imageRepository = imageRepository;
    this.productRepository = productRepository;
  }

  @Transactional
  public ImageResponseDTO create(ImageRequestDTO request) {
    MultipartFile file = request.file();
    if (file == null || file.isEmpty()) {
      throw new IllegalArgumentException("El archivo de imagen es obligatorio y no puede estar vacio");
    }

    Product product = productRepository.findById(request.productId())
        .orElseThrow(() -> new ResourceNotFoundException("El producto no fue encontrado"));

    String contentType = file.getContentType();
    if (contentType == null || (!"image/jpg".equals(contentType) && !"image/png".equals(contentType))) {
      throw new IllegalArgumentException("Solo se permiten imagenes JPG o PNG");
    }

    try {
      byte[] bytes = file.getBytes();
      String base64 = Base64.getEncoder().encodeToString(bytes);
      var image = new Image();
      image.setImagen(base64);
      image.setContentType(contentType);
      image.setProduct(product);
      Image savedImage = imageRepository.save(image);
      return toResponse(savedImage);
    } catch (IOException e) {
      throw new IllegalStateException("No se pudo leer el archivo de imagen", e);
    }
  }

  @Transactional(readOnly = true)
  public List<ImageResponseDTO> getAll() {
    List<Image> images = imageRepository.findAll();
    return images.stream().map(this::toResponse).toList();
  }

  @Transactional(readOnly = true)
  public ImageResponseDTO getById(Integer id) {
    Image image = imageRepository.findById(id)
        .orElseThrow(() -> new ResourceNotFoundException("La imagen no fue encontrada"));
    return toResponse(image);
  }

  @Transactional
  public ImageResponseDTO update(Integer id, ImageRequestDTO request) {
    Image image = imageRepository.findById(id)
        .orElseThrow(() -> new ResourceNotFoundException("La imagen no fue encontrada"));

    MultipartFile file = request.file();
    if (file == null || file.isEmpty()) {
      throw new IllegalArgumentException("El archivo de imagen es obligatorio y no puede estar vacio");
    }

    String contentType = file.getContentType();
    if (contentType == null || (!"image/jpeg".equals(contentType) && !"image/png".equals(contentType))) {
      throw new IllegalArgumentException("Solo se permiten imagenes JPG o PNG");
    }

    Product product = productRepository.findById(request.productId())
        .orElseThrow(() -> new ResourceNotFoundException("El producto no fue encontrado"));

    try {
      byte[] bytes = file.getBytes();
      String base64 = Base64.getEncoder().encodeToString(bytes);
      image.setImagen(base64);
      image.setContentType(contentType);
      image.setProduct(product);
      Image savedImage = imageRepository.save(image);
      return toResponse(savedImage);
    } catch (IOException e) {
      throw new IllegalStateException("No se pudo leer el archivo de imagen", e);
    }
  }

  @Transactional
  public void delete(Integer id) {
    Image image = imageRepository.findById(id)
        .orElseThrow(() -> new ResourceNotFoundException("La imagen no fue encontrada"));
    imageRepository.delete(image);
  }

  private ImageResponseDTO toResponse(Image image) {
    return new ImageResponseDTO(
        image.getId(),
        image.getImagen(),
        image.getContentType(),
        image.getProduct().getId());

  }

}
