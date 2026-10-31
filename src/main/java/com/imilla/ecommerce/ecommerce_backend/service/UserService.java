package com.imilla.ecommerce.ecommerce_backend.service;

import java.util.List;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.imilla.ecommerce.ecommerce_backend.dto.request.UserRequestDTO;
import com.imilla.ecommerce.ecommerce_backend.dto.response.UserResponseDTO;
import com.imilla.ecommerce.ecommerce_backend.entity.User;
import com.imilla.ecommerce.ecommerce_backend.exception.EmailAlreadyExistsException;
import com.imilla.ecommerce.ecommerce_backend.exception.ResourceNotFoundException;
import com.imilla.ecommerce.ecommerce_backend.repository.UserRepository;

import lombok.AllArgsConstructor;

@Service
@AllArgsConstructor
public class UserService {

    private final PasswordEncoder passwordEncoder;
    private final UserRepository userRepository;

    /**
     * Obtiene la lista de todos los usuarios registrados.
     *
     * @return lista de usuarios existentes en el sistema
     */
    @Transactional(readOnly = true)
    public List<UserResponseDTO> getAll() {
        return userRepository.findAll().stream()
                .map(this::toResponse)
                .toList();
    }

    /**
     * Obtiene un usuario por su identificador.
     *
     * @param id identificador unico del usuario
     * @return el usuario encontrado
     * @throws ResourceNotFoundException si no existe el usuario
     */
    @Transactional(readOnly = true)
    public UserResponseDTO getById(Integer id) {
        return toResponse(findOrThrow(id));
    }

    /**
     * Actualiza los datos de un usuario existente.
     *
     * <p>
     * Si el correo indicado pertenece a otro usuario se lanza
     * {@link EmailAlreadyExistsException}.
     * </p>
     *
     * @param id      identificador del usuario a actualizar
     * @param request nuevos datos del usuario
     * @return el usuario actualizado
     * @throws ResourceNotFoundException   si no existe el usuario
     * @throws EmailAlreadyExistsException si el email pertenece a otro usuario
     */
    @Transactional
    public UserResponseDTO update(Integer id, UserRequestDTO request) {
        User user = findOrThrow(id);

        
        boolean emailInUse = userRepository.existsByEmail(request.email())
                && !user.getEmail().equals(request.email());
        if (emailInUse) {
            throw new EmailAlreadyExistsException(request.email());
        }

        setAttributes(user, request);

        return toResponse(userRepository.save(user));
    }

    /**
     * Elimina un usuario por su identificador.
     *
     * <p>
     * Debido al {@code cascade = ALL} sobre sus direcciones, estas se
     * eliminan tambien.
     * </p>
     *
     * @param id identificador del usuario a eliminar
     * @throws ResourceNotFoundException si no existe el usuario
     */
    @Transactional
    public void delete(Integer id) {
        userRepository.delete(findOrThrow(id));
    }

    /**
     * Busca un usuario o lanza excepcion si no existe.
     * Metodo auxiliar para evitar repetir la logica de busqueda y excepcion en
     * varios metodos.
     * 
     * @param id identificador del usuario
     * @return el usuario encontrado
     * @throws ResourceNotFoundException si no existe el usuario
     */
    private User findOrThrow(Integer id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "El usuario con id " + id + " no existe"));
    }

    private void setAttributes(User user, UserRequestDTO request) {
        user.setName(request.name().trim());
        user.setLastName(request.lastName().trim());
        user.setEmail(request.email().trim().toLowerCase());
        user.setPassword(passwordEncoder.encode(request.password()));
        user.setPhone(request.phone().trim());
        user.setRole(request.role());
    }

    /**
     * Convierte una entidad User a su DTO de respuesta.
     *
     * <p>
     * La contrasena nunca se incluye en la respuesta.
     * </p>
     *
     * @param user entidad a convertir
     * @return DTO con los datos publicos del usuario
     */
    private UserResponseDTO toResponse(User user) {
        return new UserResponseDTO(
                user.getId(),
                user.getName(),
                user.getLastName(),
                user.getEmail(),
                user.getPhone(),
                user.getRole());
    }
}
