package com.imilla.ecommerce.ecommerce_backend.dto.response;

public record AddressResponseDTO (
    Integer id,
    String province,
    String department,
    String district,
    String streetAddress
) {
}
