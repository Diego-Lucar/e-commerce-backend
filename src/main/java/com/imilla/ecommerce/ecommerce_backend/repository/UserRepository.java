package com.imilla.ecommerce.ecommerce_backend.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.imilla.ecommerce.ecommerce_backend.entity.User;

public interface UserRepository extends JpaRepository<User, Integer> {

    /**
     * Busca un usuario por su correo electronico.
     *
     * @param email correo electronico del usuario
     * @return el usuario encontrado o {@code empty} si no existe
     */
    Optional<User> findByEmail(String email);

    /**
     * Verifica si ya existe un usuario registrado con el correo indicado.
     *
     * @param email correo electronico a comprobar
     * @return {@code true} si el email ya esta en uso
     */
    boolean existsByEmail(String email);
}
