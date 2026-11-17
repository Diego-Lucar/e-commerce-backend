package com.imilla.ecommerce.ecommerce_backend.dto.response;

/**
 * Referencia a una imagen de un producto.
 *
 * <p>
 * No transporta el contenido: el cliente descarga los bytes desde
 * {@code GET /api/images/{id}/content}. Asi el navegador puede cachear la
 * imagen y el JSON del catalogo no se infla con el base64.
 * </p>
 *
 * @param id          identificador de la imagen
 * @param contentType tipo MIME real de la imagen ({@code image/png},
 *                    {@code image/jpeg} o {@code image/webp})
 * @author Diego-Lucar
 * @since 1.0
 */
public record ProductImageDTO(
        Integer id,
        String contentType) {
}
