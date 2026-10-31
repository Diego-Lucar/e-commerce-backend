package com.imilla.ecommerce.ecommerce_backend.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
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
     * @param userId identificador del usuario
     * @return lista de direcciones
     */
    @GetMapping
    public ResponseEntity<List<AddressResponseDTO>> findAllByUser(@PathVariable Integer userId) {
        return ResponseEntity.ok(addressService.getAllByUser(userId));
    }

    /**
     * Obtiene una direccion concreta de un usuario.
     *
     * @param userId identificador del usuario
     * @param id     identificador de la direccion
     * @return la direccion encontrada
     */
    @GetMapping("/{id}")
    public ResponseEntity<AddressResponseDTO> findById(@PathVariable Integer userId,
            @PathVariable Integer id) {
        return ResponseEntity.ok(addressService.getById(userId, id));
    }

    /**
     * Crea una direccion para el usuario indicado.
     *
     * @param userId  identificador del usuario
     * @param request datos de la direccion
     * @return la direccion creada con estado 201
     */
    @PostMapping
    public ResponseEntity<AddressResponseDTO> create(@PathVariable Integer userId,
            @Valid @RequestBody AddressRequestDTO request) {
        var response = addressService.create(userId, request);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * Actualiza una direccion existente del usuario.
     *
     * @param userId  identificador del usuario
     * @param id      identificador de la direccion
     * @param request nuevos datos de la direccion
     * @return la direccion actualizada
     */
    @PutMapping("/{id}")
    public ResponseEntity<AddressResponseDTO> update(@PathVariable Integer userId,
            @PathVariable Integer id, @Valid @RequestBody AddressRequestDTO request) {
        var response = addressService.update(userId, id, request);

        return ResponseEntity.ok(response);
    }

    /**
     * Elimina una direccion del usuario.
     *
     * @param userId identificador del usuario
     * @param id     identificador de la direccion
     * @return respuesta 204 sin contenido
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Integer userId, @PathVariable Integer id) {
        addressService.delete(userId, id);

        return ResponseEntity.noContent().build();
    }
}