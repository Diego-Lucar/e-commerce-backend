package com.imilla.ecommerce.ecommerce_backend.service;

import java.io.IOException;
import java.util.Arrays;
import java.util.Base64;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import com.imilla.ecommerce.ecommerce_backend.dto.request.BannerRequestDTO;
import com.imilla.ecommerce.ecommerce_backend.dto.response.BannerResponseDTO;
import com.imilla.ecommerce.ecommerce_backend.entity.Banner;
import com.imilla.ecommerce.ecommerce_backend.exception.ResourceNotFoundException;
import com.imilla.ecommerce.ecommerce_backend.repository.BannerRepository;

@Service
@RequiredArgsConstructor
public class BannerService {

    private final BannerRepository bannerRepository;
    private final Cloudinary cloudinary;

    @Transactional
    public BannerResponseDTO upload(BannerRequestDTO request) {

        if (request == null || request.file() == null || request.file().isEmpty()) {
            throw new IllegalArgumentException("La imagen del banner es obligatoria y no puede estar vacía");
        }

        MultipartFile file = request.file();

        List<String> extensions = Arrays.asList("jpg", "jpeg", "png", "webp");
        String originalFilename = file.getOriginalFilename();
        int lastDot = originalFilename == null ? -1 : originalFilename.lastIndexOf('.');
        String extension = lastDot < 0
                ? ""
                : originalFilename.substring(lastDot + 1).toLowerCase(Locale.ROOT);

        if (!extensions.contains(extension)) {
            throw new IllegalArgumentException("Extension no permitida");
        }

        try {
            Map<String, Object> resultUpload = cloudinary.uploader().upload(
                    file.getBytes(),
                    ObjectUtils.asMap("folder", "library", "resource_type", "image"));
            Object secureUrl = resultUpload.get("secure_url");
            if (secureUrl == null) {
                throw new IllegalStateException("Cloudinary no devolvio la URL de la imagen");
            }

            Banner banner = new Banner();
            banner.setContentType(file.getContentType() == null
                    ? "image/" + ("jpg".equals(extension) || "jpeg".equals(extension) ? "jpeg" : extension)
                    : file.getContentType());
            banner.setBanner(secureUrl.toString());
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
        Banner banner = findOrException(id);
        return toResponse(banner);
    }

    @Transactional
    public BannerResponseDTO update(Integer id, BannerRequestDTO request) {
        Banner banner = findOrException(id);
        if (request == null || request.file() == null || request.file().isEmpty()) {
            throw new IllegalArgumentException("La imagen del banner es obligatoria y no puede estar vacía");
        }

        MultipartFile file = request.file();
        String originalFilename = file.getOriginalFilename();
        int lastDot = originalFilename == null ? -1 : originalFilename.lastIndexOf('.');
        String extension = lastDot < 0
                ? ""
                : originalFilename.substring(lastDot + 1).toLowerCase(Locale.ROOT);

        if (!Arrays.asList("jpg", "jpeg", "png", "webp").contains(extension)) {
            throw new IllegalArgumentException("Extension no permitida");
        }

        try {
            Map<String, Object> resultUpload = cloudinary.uploader().upload(
                    file.getBytes(),
                    ObjectUtils.asMap("folder", "library", "resource_type", "image"));
            Object secureUrl = resultUpload.get("secure_url");
            if (secureUrl == null) {
                throw new IllegalStateException("Cloudinary no devolvio la URL de la imagen");
            }

            String contentType = file.getContentType();
            banner.setBanner(secureUrl.toString());
            banner.setContentType(contentType == null
                    ? "image/" + ("jpg".equals(extension) || "jpeg".equals(extension) ? "jpeg" : extension)
                    : contentType);
            Banner savedBanner = bannerRepository.save(banner);
            return toResponse(savedBanner);
        } catch (IOException e) {
            throw new IllegalStateException("No se pudo leer el archivo de la imagen del banner", e);
        }
    }

    // Busca el banner por id para cambiar su estado
    @Transactional
    public BannerResponseDTO updateActive(Integer id, boolean active) {
        Banner banner = findOrException(id);
        banner.setActive(active);
        Banner savedBanner = bannerRepository.save(banner);
        return toResponse(savedBanner);
    }

    @Transactional
    public void delete(Integer id) {
        Banner banner = findOrException(id);
        bannerRepository.delete(banner);
    }

    //METODOS AUXILIARES

    private Banner findOrException(Integer id){
      return bannerRepository.findById(id).orElseThrow(
              () -> new ResourceNotFoundException("banner no encontrado")
      );
    }

    private BannerResponseDTO toResponse(Banner banner) {
        return new BannerResponseDTO(
                banner.getId(),
                banner.getBanner(),
                banner.getContentType(),
                banner.getActive());

    }

}
