package com.imilla.ecommerce.ecommerce_backend.service;

import java.io.IOException;
import java.util.Base64;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import com.imilla.ecommerce.ecommerce_backend.dto.request.BannerRequestDTO;
import com.imilla.ecommerce.ecommerce_backend.dto.response.BannerResponseDTO;
import com.imilla.ecommerce.ecommerce_backend.entity.Banner;
import com.imilla.ecommerce.ecommerce_backend.exception.ResourceNotFoundException;
import com.imilla.ecommerce.ecommerce_backend.repository.BannerRepository;

@Service
public class BannerService {

  private final BannerRepository bannerRepository;

  public BannerService(BannerRepository bannerRepository) {
    this.bannerRepository = bannerRepository;
  }

  public BannerResponseDTO create(BannerRequestDTO request) {
    MultipartFile file = request.file();
    if (file == null || file.isEmpty()) {
      throw new IllegalArgumentException("La imagen del banner es obligatorio y no puede estar vacia");
    }

    String contentType = file.getContentType();
    if (contentType == null || (!"image/jpeg".equals(contentType) && !"image/png".equals(contentType))) {
      throw new IllegalArgumentException("Solo se permiten imagenes JPG o PNG");

    }

    try {
      byte[] bytes = file.getBytes();
      String base64 = Base64.getEncoder().encodeToString(bytes);
      var banner = new Banner();
      banner.setBanner(base64);
      banner.setContentType(contentType);
      banner.setActive(true);
      Banner savedBanner = bannerRepository.save(banner);
      return toResponse(savedBanner);
    } catch (IOException e) {
      throw new IllegalStateException("No se pudo leer la imagen del banner", e);
    }
  }

  @Transactional(readOnly = true)
  public List<BannerResponseDTO> getAll() {
    List<Banner> banners = bannerRepository.findAll();
    return banners.stream().map(this::toResponse).toList();
  }

  @Transactional(readOnly = true)
  public BannerResponseDTO getById(Integer id) {
    Banner banner = bannerRepository.findById(id)
        .orElseThrow(() -> new ResourceNotFoundException("La imagen no fue encontrada"));
    return toResponse(banner);
  }

  @Transactional
  public BannerResponseDTO update(Integer id, BannerRequestDTO request) {
    Banner banner = bannerRepository.findById(id)
        .orElseThrow(() -> new ResourceNotFoundException("La imagen no fue encontrada"));

    MultipartFile file = request.file();
    if (file == null || file.isEmpty()) {
      throw new IllegalArgumentException("El archivo de imagen del banner es obligatorio y no puede estar vacio");
    }

    String contentType = file.getContentType();
    if (contentType == null || (!"image/jpeg".equals(contentType) && !"image/png".equals(contentType))) {
      throw new IllegalArgumentException("Solo se permiten imagenes JPG o PNG");
    }

    try {
      byte[] bytes = file.getBytes();
      String base64 = Base64.getEncoder().encodeToString(bytes);
      banner.setBanner(base64);
      banner.setContentType(contentType);
      Banner savedBanner = bannerRepository.save(banner);
      return toResponse(savedBanner);
    } catch (IOException e) {
      throw new IllegalStateException("No se pudo leer el archivo de la imagen del banner", e);
    }
  }

  // Busca el banner por id para cambiar su estado
  @Transactional
  public BannerResponseDTO updateActive(Integer id, boolean active) {
    Banner banner = bannerRepository.findById(id)
        .orElseThrow(() -> new ResourceNotFoundException("El banner no fue encontrado"));
    banner.setActive(active);
    Banner savedBanner = bannerRepository.save(banner);
    return toResponse(savedBanner);
  }

  @Transactional
  public void delete(Integer id) {
    Banner banner = bannerRepository.findById(id)
        .orElseThrow(() -> new ResourceNotFoundException("La imagen no fue encontrada"));
    bannerRepository.delete(banner);
  }

  private BannerResponseDTO toResponse(Banner banner) {
    return new BannerResponseDTO(
        banner.getId(),
        banner.getBanner(),
        banner.getContentType(),
        banner.getActive());

  }

}
