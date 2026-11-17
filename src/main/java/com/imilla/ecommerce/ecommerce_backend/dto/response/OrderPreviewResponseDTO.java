package com.imilla.ecommerce.ecommerce_backend.dto.response;

import java.math.BigDecimal;
import java.util.List;

public record OrderPreviewResponseDTO(
        boolean valid,
        List<PreviewLineDTO> items,
        BigDecimal total,
        List<String> messages
) {
    public record PreviewLineDTO(
            Integer variantId,
            String productName,
            String colorName,
            String sizeName,
            BigDecimal unitPrice,
            Integer quantity,
            Integer availableStock,
            BigDecimal subtotal,
            boolean available,
            String message
    ){}
}
