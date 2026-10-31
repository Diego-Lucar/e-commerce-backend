package com.imilla.ecommerce.ecommerce_backend.exception;


public class ResourceNotFoundException extends RuntimeException {

    /**
     * Crea la excepcion con un mensaje descriptivo.
     *
     * @param message descripcion del recurso que no fue encontrado
     */
    public ResourceNotFoundException(String message) {
        super(message);
    }
}
