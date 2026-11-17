package com.imilla.ecommerce.ecommerce_backend.exception;

import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * Maneja las excepciones comunes producidas por las peticiones REST.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

        /**
         * Convierte los errores de validacion de un DTO en una respuesta JSON legible.
         *
         * @param exception excepcion producida al validar el cuerpo de la peticion
         * @return respuesta HTTP 400 con los mensajes agrupados por campo
         */
        @ExceptionHandler(MethodArgumentNotValidException.class)
        public ResponseEntity<ValidationErrorResponse> handleValidationErrors(
                        MethodArgumentNotValidException exception) {
                Map<String, String> errors = new LinkedHashMap<>();

                exception.getBindingResult().getFieldErrors()
                                .forEach(error -> errors.putIfAbsent(error.getField(), error.getDefaultMessage()));

                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                                .body(new ValidationErrorResponse("Error de validacion", errors));
        }

        /**
         * Convierte un recurso inexistente en una respuesta HTTP 404 legible.
         *
         * @param exception excepcion de recurso no encontrado
         * @return respuesta HTTP 404 con el mensaje del recurso
         */
        @ExceptionHandler(ResourceNotFoundException.class)
        public ResponseEntity<NotFoundResponse> handleResourceNotFound(
                        ResourceNotFoundException exception) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                                .body(new NotFoundResponse(exception.getMessage()));
        }

        /**
         * Convierte un email duplicado en una respuesta HTTP 409 legible.
         *
         * @param exception excepcion de email ya registrado
         * @return respuesta HTTP 409 con el mensaje del conflicto
         */
        @ExceptionHandler(EmailAlreadyExistsException.class)
        public ResponseEntity<NotFoundResponse> handleEmailAlreadyExists(
                        EmailAlreadyExistsException exception) {
                return ResponseEntity.status(HttpStatus.CONFLICT)
                                .body(new NotFoundResponse(exception.getMessage()));
        }

        /**
         * Convierte un conflicto de concurrencia en una respuesta HTTP 409 legible.
         *
         * <p>
         * Ocurre cuando dos operaciones intentan modificar a la vez la misma
         * variante de producto, por ejemplo dos checkouts compitiendo por la
         * ultima unidad disponible. El bloqueo optimista evita el overselling;
         * este handler traduce el conflicto a un 409 en lugar de un 500 para que
         * Angular pueda reintentar o refrescar la disponibilidad.
         * </p>
         *
         * @param exception excepcion producida por un conflicto de version
         * @return respuesta HTTP 409 con el mensaje del conflicto
         */
        @ExceptionHandler(OptimisticLockingFailureException.class)
        public ResponseEntity<ErrorResponse> handleOptimisticLock(
                        OptimisticLockingFailureException exception) {
                return ResponseEntity.status(HttpStatus.CONFLICT)
                                .body(new ErrorResponse(
                                                "El stock o el estado del pedido cambio mientras se procesaba la solicitud. Vuelve a intentarlo."));
        }

        /**
         * Convierte una violacion de integridad de datos en una respuesta HTTP 409 legible.
         *
         * <p>
         * Cubre duplicados por restricciones {@code unique} y referencias que ya
         * no existen. No expone el detalle tecnico de la base de datos al
         * cliente.
         * </p>
         *
         * @param exception excepcion producida por una restriccion de la base de datos
         * @return respuesta HTTP 409 con el mensaje del conflicto
         */
        @ExceptionHandler(DataIntegrityViolationException.class)
        public ResponseEntity<ErrorResponse> handleDataIntegrityViolation(
                        DataIntegrityViolationException exception) {
                return ResponseEntity.status(HttpStatus.CONFLICT)
                                .body(new ErrorResponse(
                                                "No se pudo completar la operacion por un conflicto de datos. Vuelve a intentarlo."));
        }

        /**
         * Convierte un fallo de autenticacion en una respuesta HTTP 401 legible.
         *
         * <p>
         * Cubre credenciales invalidas, cuentas bloqueadas o deshabilitadas y
         * usuarios inexistentes. El mensaje es generico a proposito para no
         * revelar si el correo existe en el sistema.
         * </p>
         *
         * @param exception excepcion de autenticacion producida al validar credenciales
         * @return respuesta HTTP 401 con el mensaje del error
         */
        @ExceptionHandler(AuthenticationException.class)
        public ResponseEntity<ErrorResponse> handleAuthenticationException(AuthenticationException exception) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                                .body(new ErrorResponse("Credenciales invalidas"));
        }

        /**
         * Convierte un cuerpo JSON ilegible en una respuesta HTTP 400 legible.
         *
         * @param exception excepcion producida al leer el cuerpo de la peticion
         * @return respuesta HTTP 400 con el mensaje del error
         */
        @ExceptionHandler(HttpMessageNotReadableException.class)
        public ResponseEntity<ErrorResponse> handleUnreadableBody(HttpMessageNotReadableException exception) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                                .body(new ErrorResponse("Cuerpo de la peticion invalido"));
        }

        /**
         * Convierte un argumento invalido en una respuesta HTTP 400 legible.
         *
         * @param exception excepcion producida por un argumento invalido
         * @return respuesta HTTP 400 con el mensaje del error
         */
        @ExceptionHandler(IllegalArgumentException.class)
        public ResponseEntity<ErrorResponse> handleIlegalArgument(IllegalArgumentException exception) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                                .body(new ErrorResponse(exception.getMessage()));
        }

        /**
         * Convierte un estado ilegal en una respuesta HTTP 500 legible.
         *
         * @param exception excepcion producida por un estado interno invalido
         * @return respuesta HTTP 500 con el mensaje del error
         */
        @ExceptionHandler(IllegalStateException.class)
        public ResponseEntity<ErrorResponse> handleIllegalState(IllegalStateException exception) {
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                                .body(new ErrorResponse(exception.getMessage()));
        }

        /**
         * Representa la respuesta de errores generales.
         *
         * @param message descripcion del error
         */
        public record ErrorResponse(String message) {
        }

        /**
         * Representa la respuesta de errores de validacion.
         *
         * @param message mensaje general del error
         * @param errors  mensajes asociados a cada campo invalido
         */
        public record ValidationErrorResponse(String message, Map<String, String> errors) {
        }

        /**
         * Representa la respuesta de un recurso no encontrado.
         *
         * @param message descripcion del recurso que no fue encontrado
         */
        public record NotFoundResponse(String message) {
        }
}