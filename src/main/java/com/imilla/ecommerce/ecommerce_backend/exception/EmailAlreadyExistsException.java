package com.imilla.ecommerce.ecommerce_backend.exception;


public class EmailAlreadyExistsException extends RuntimeException {

    /**
     * Crea la excepcion con el correo en conflicto.
     *
     * @param email correo electronico que ya esta registrado
     */
    public EmailAlreadyExistsException(String email) {
        super("El email " + email + " ya esta registrado");
    }
}
