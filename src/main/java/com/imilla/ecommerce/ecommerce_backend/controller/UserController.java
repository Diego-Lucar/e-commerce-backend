package com.imilla.ecommerce.ecommerce_backend.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.imilla.ecommerce.ecommerce_backend.dto.request.UserRequestDTO;
import com.imilla.ecommerce.ecommerce_backend.dto.response.UserResponseDTO;
import com.imilla.ecommerce.ecommerce_backend.service.UserService;

import jakarta.validation.Valid;
import lombok.AllArgsConstructor;

@RestController
@RequestMapping("/api/users")
@AllArgsConstructor
@PreAuthorize ("hasRole('ADMIN')")
public class UserController {

    private final UserService userService;

    /**
     * Lista todos los usuarios registrados.
     *
     * @return lista de usuarios
     */
    @GetMapping
    public ResponseEntity<List<UserResponseDTO>> findAll() {
        return ResponseEntity.ok(userService.getAll());
    }

    /**
     * Obtiene un usuario por su identificador.
     *
     * @param id identificador del usuario
     * @return el usuario encontrado
     */
    @GetMapping("/{id}")
    public ResponseEntity<UserResponseDTO> findById(@PathVariable Integer id) {
        return ResponseEntity.ok(userService.getById(id));
    }

    /**
     * Actualiza un usuario existente.
     *
     * @param id      identificador del usuario
     * @param request nuevos datos del usuario
     * @return el usuario actualizado
     */
    @PutMapping("/{id}")
    public ResponseEntity<UserResponseDTO> update(@PathVariable Integer id,
            @Valid @RequestBody UserRequestDTO request) {
        var response = userService.update(id, request);

        return ResponseEntity.ok(response);
    }

    /**
     * Elimina un usuario.
     *
     * @param id identificador del usuario
     * @return respuesta 204 sin contenido
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Integer id) {
        userService.delete(id);

        return ResponseEntity.noContent().build();
    }
}
