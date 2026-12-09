package com.imilla.ecommerce.ecommerce_backend.dto.request;

import org.springframework.web.multipart.MultipartFile;

public record BannerRequestDTO(
    MultipartFile file,
    MultipartFile mobileFile) {
}