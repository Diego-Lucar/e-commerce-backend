package com.imilla.ecommerce.ecommerce_backend.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.imilla.ecommerce.ecommerce_backend.dto.request.AddressRequestDTO;
import com.imilla.ecommerce.ecommerce_backend.dto.response.AddressResponseDTO;
import com.imilla.ecommerce.ecommerce_backend.entity.User;
import com.imilla.ecommerce.ecommerce_backend.service.AddressService;

import jakarta.validation.Valid;
import lombok.AllArgsConstructor;


@RestController
@RequestMapping("/api/users/{userId}/addresses")
@AllArgsConstructor
public class AddressController {

    private final AddressService addressService;

    /**
     * Lista todas las direcciones de un usuario.
     *
     * @param user   usuario autenticado tomado del token JWT
     * @param userId identificador del usuario dueno de las direcciones
     * @return lista de direcciones
     * @throws AccessDeniedException si el identificador de la ruta no corresponde al usuario autenticado
     */
    @GetMapping
    public ResponseEntity<List<AddressResponseDTO>> findAllByUser(
            @AuthenticationPrincipal User user, @PathVariable Integer userId) {
        assertOwnership(user, userId);
        return ResponseEntity.ok(addressService.getAllByUser(userId));
    }

    /**
     * Obtiene una direccion concreta de un usuario.
     *
     * @param user   usuario autenticado tomado del token JWT
     * @param userId identificador del usuario dueno de la direccion
     * @param id     identificador de la direccion
     * @return la direccion encontrada
     * @throws AccessDeniedException si el identificador de la ruta no corresponde al usuario autenticado
     */
    @GetMapping("/{id}")
    public ResponseEntity<AddressResponseDTO> findById(@AuthenticationPrincipal User user,
            @PathVariable Integer userId, @PathVariable Integer id) {
        assertOwnership(user, userId);
        return ResponseEntity.ok(addressService.getById(userId, id));
    }

    /**
     * Crea una direccion para el usuario indicado.
     *
     * @param user    usuario autenticado tomado del token JWT
     * @param userId  identificador del usuario dueno de la direccion
     * @param request datos de la direccion
     * @return la direccion creada con estado 201
     * @throws AccessDeniedException si el identificador de la ruta no corresponde al usuario autenticado
     */
    @PostMapping
    public ResponseEntity<AddressResponseDTO> create(@AuthenticationPrincipal User user,
            @PathVariable Integer userId, @Valid @RequestBody AddressRequestDTO request) {
        assertOwnership(user, userId);
        var response = addressService.create(userId, request);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * Actualiza una direccion existente del usuario.
     *
     * @param user    usuario autenticado tomado del token JWT
     * @param userId  identificador del usuario dueno de la direccion
     * @param id      identificador de la direccion
     * @param request nuevos datos de la direccion
     * @return la direccion actualizada
     * @throws AccessDeniedException si el identificador de la ruta no corresponde al usuario autenticado
     */
    @PutMapping("/{id}")
    public ResponseEntity<AddressResponseDTO> update(@AuthenticationPrincipal User user,
            @PathVariable Integer userId, @PathVariable Integer id,
            @Valid @RequestBody AddressRequestDTO request) {
        assertOwnership(user, userId);
        var response = addressService.update(userId, id, request);

        return ResponseEntity.ok(response);
    }

    /**
     * Elimina una direccion del usuario.
     *
     * @param user   usuario autenticado tomado del token JWT
     * @param userId identificador del usuario dueno de la direccion
     * @param id     identificador de la direccion
     * @return respuesta 204 sin contenido
     * @throws AccessDeniedException si el identificador de la ruta no corresponde al usuario autenticado
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@AuthenticationPrincipal User user,
            @PathVariable Integer userId, @PathVariable Integer id) {
        assertOwnership(user, userId);
        addressService.delete(userId, id);

        return ResponseEntity.noContent().build();
    }

    /**
     * Verifica que el usuario autenticado solo acceda a sus propias direcciones.
     *
     * <p>
     * El identificador de la ruta no es confiable por si solo: sin esta
     * comprobacion cualquier usuario autenticado podria leer o modificar las
     * direcciones de otro cambiando el {@code userId} de la URL.
     * </p>
     *
     * @param authenticatedUser usuario tomado del token JWT
     * @param userId            identificador recibido en la ruta
     * @throws AccessDeniedException si el identificador de la ruta no corresponde
     *                               al usuario autenticado
     */
    private void assertOwnership(User authenticatedUser, Integer userId) {
        if (!authenticatedUser.getId().equals(userId)) {
            throw new AccessDeniedException("No puedes acceder a las direcciones de otro usuario");
        }
    }
}
