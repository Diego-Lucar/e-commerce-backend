package com.imilla.ecommerce.ecommerce_backend.service;

import java.io.IOException;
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

        try {
            Banner banner = new Banner();
            banner.setBanner(uploadImage(request.file()));
            banner.setMobileBanner(uploadOptionalImage(request.mobileFile()));
            banner.setContentType(contentType(request.file()));
            banner.setActive(true);
            return toResponse(bannerRepository.save(banner));
        } catch (IOException e) {
            throw new IllegalStateException("No se pudieron leer las imágenes del banner", e);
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
        boolean hasDesktopImage = request != null && request.file() != null && !request.file().isEmpty();
        boolean hasMobileImage = request != null && request.mobileFile() != null && !request.mobileFile().isEmpty();
        if (!hasDesktopImage && !hasMobileImage) {
            throw new IllegalArgumentException("Selecciona una imagen para actualizar el banner");
        }

        try {
            if (hasDesktopImage) {
                banner.setBanner(uploadImage(request.file()));
                banner.setContentType(contentType(request.file()));
            }
            if (hasMobileImage) {
                banner.setMobileBanner(uploadImage(request.mobileFile()));
            }
            return toResponse(bannerRepository.save(banner));
        } catch (IOException e) {
            throw new IllegalStateException("No se pudieron leer las imágenes del banner", e);
        }
    }

    @Transactional
    public BannerResponseDTO updateActive(Integer id, boolean active) {
        Banner banner = findOrException(id);
        banner.setActive(active);
        return toResponse(bannerRepository.save(banner));
    }

    @Transactional
    public void delete(Integer id) {
        Banner banner = findOrException(id);
        bannerRepository.delete(banner);
    }

    private Banner findOrException(Integer id) {
        return bannerRepository.findById(id).orElseThrow(
                () -> new ResourceNotFoundException("banner no encontrado"));
    }

    private String uploadOptionalImage(MultipartFile file) throws IOException {
        return file == null || file.isEmpty() ? null : uploadImage(file);
    }

    private String uploadImage(MultipartFile file) throws IOException {
        String originalFilename = file.getOriginalFilename();
        int lastDot = originalFilename == null ? -1 : originalFilename.lastIndexOf('.');
        String extension = lastDot < 0 ? "" : originalFilename.substring(lastDot + 1).toLowerCase(Locale.ROOT);
        if (!List.of("jpg", "jpeg", "png", "webp").contains(extension)) {
            throw new IllegalArgumentException("Extension no permitida");
        }

        Map<String, Object> resultUpload = cloudinary.uploader().upload(
                file.getBytes(), ObjectUtils.asMap("folder", "library", "resource_type", "image"));
        Object secureUrl = resultUpload.get("secure_url");
        if (secureUrl == null) {
            throw new IllegalStateException("Cloudinary no devolvio la URL de la imagen");
        }
        return secureUrl.toString();
    }

    private String contentType(MultipartFile file) {
        if (file.getContentType() != null) return file.getContentType();
        String filename = file.getOriginalFilename();
        int lastDot = filename == null ? -1 : filename.lastIndexOf('.');
        String extension = lastDot < 0 ? "" : filename.substring(lastDot + 1).toLowerCase(Locale.ROOT);
        return "image/" + ("jpg".equals(extension) || "jpeg".equals(extension) ? "jpeg" : extension);
    }

    private BannerResponseDTO toResponse(Banner banner) {
        return new BannerResponseDTO(
                banner.getId(),
                banner.getBanner(),
                banner.getMobileBanner(),
                banner.getContentType(),
                banner.getActive());
    }
}