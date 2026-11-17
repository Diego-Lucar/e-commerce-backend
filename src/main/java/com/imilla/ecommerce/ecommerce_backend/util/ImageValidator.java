package com.imilla.ecommerce.ecommerce_backend.util;

import java.util.Locale;
import java.util.Set;

import org.springframework.web.multipart.MultipartFile;

/**
 * Validacion comun de los archivos de imagen aceptados por el catalogo.
 *
 * <p>
 * Centraliza la lista de tipos MIME permitidos para que todos los servicios
 * acepten exactamente lo mismo. Los navegadores envian {@code image/jpeg} para
 * los JPG (nunca {@code image/jpg}), por lo que ese es el valor valido.
 * </p>
 *
 * @author Diego-Lucar
 * @since 1.0
 */
public final class ImageValidator {

    private static final Set<String> ALLOWED_CONTENT_TYPES =
            Set.of("image/png", "image/jpeg", "image/webp");

    private ImageValidator() {
    }

    /**
     * Comprueba que el archivo recibido sea una imagen permitida.
     *
     * @param file archivo recibido en la peticion multipart
     * @return tipo MIME normalizado en minusculas
     * @throws IllegalArgumentException si el archivo esta vacio o su tipo no esta permitido
     */
    public static String validate(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("El archivo de imagen es obligatorio y no puede estar vacio");
        }

        String contentType = file.getContentType();
        if (contentType == null
                || !ALLOWED_CONTENT_TYPES.contains(contentType.toLowerCase(Locale.ROOT))) {
            throw new IllegalArgumentException("Solo se permiten imagenes JPG, PNG o WEBP");
        }
        return contentType.toLowerCase(Locale.ROOT);
    }
}
