package com.imilla.ecommerce.ecommerce_backend.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.imilla.ecommerce.ecommerce_backend.dto.request.AddressRequestDTO;
import com.imilla.ecommerce.ecommerce_backend.dto.response.AddressResponseDTO;
import com.imilla.ecommerce.ecommerce_backend.entity.Address;
import com.imilla.ecommerce.ecommerce_backend.entity.User;
import com.imilla.ecommerce.ecommerce_backend.exception.ResourceNotFoundException;
import com.imilla.ecommerce.ecommerce_backend.repository.AddressRepository;
import com.imilla.ecommerce.ecommerce_backend.repository.UserRepository;

import lombok.AllArgsConstructor;

/**
 * Servicio para la gestión de direcciones asociadas a usuarios.
 *
 * <p>Centraliza las operaciones de consulta, creación, actualización y
 * eliminación de direcciones, validando siempre la relación entre la dirección
 * y su usuario propietario.</p>
 */
@Service
@AllArgsConstructor
public class AddressService {

    private final AddressRepository addressRepository;
    private final UserRepository userRepository;

    /**
     * Lista todas las direcciones de un usuario.
     *
     * @param userId identificador del usuario propietario
     * @return direcciones del usuario
     * @throws ResourceNotFoundException si el usuario no existe
     */
    @Transactional(readOnly = true)
    public List<AddressResponseDTO> getAllByUser(Integer userId) {
        requireUser(userId);

        return addressRepository.findByUserId(userId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    /**
     * Obtiene una dirección concreta de un usuario.
     *
     * @param userId identificador del usuario propietario
     * @param id     identificador de la direccion
     * @return la direccion encontrada
     * @throws ResourceNotFoundException si el usuario no existe, la dirección no existe
     *         o no pertenece al usuario
     */
    @Transactional(readOnly = true)
    public AddressResponseDTO getById(Integer userId, Integer id) {
        var address = findOwnAddress(userId, id);
        return toResponse(address);
    }

    /**
     * Crea una dirección para el usuario indicado.
     *
     * @param userId  identificador del usuario propietario
     * @param request datos de la direccion a crear
     * @return la direccion creada con su ID generado
     * @throws ResourceNotFoundException si el usuario no existe
     */
    @Transactional
    public AddressResponseDTO create(Integer userId, AddressRequestDTO request) {
        var user = requireUser(userId);
        var address = new Address();

        address.setUser(user);
        setAttributes(address, request);

        return toResponse(addressRepository.save(address));
    }

    /**
     * Actualiza una dirección existente de un usuario.
     *
     * @param userId  identificador del usuario propietario
     * @param id      identificador de la direccion a actualizar
     * @param request nuevos datos de la direccion
     * @return la direccion actualizada
     * @throws ResourceNotFoundException si el usuario no existe, la dirección no existe
     *         o no pertenece al usuario
     */
    @Transactional
    public AddressResponseDTO update(Integer userId, Integer id, AddressRequestDTO request) {
        var address = findOwnAddress(userId, id);
        setAttributes(address, request);

        return toResponse(addressRepository.save(address));
    }

    /**
     * Elimina una dirección de un usuario.
     *
     * @param userId identificador del usuario propietario
     * @param id     identificador de la direccion a eliminar
     * @throws ResourceNotFoundException si el usuario no existe, la dirección no existe
     *         o no pertenece al usuario
     */
    @Transactional
    public void delete(Integer userId, Integer id) {
        var address = findOwnAddress(userId, id);
        addressRepository.delete(address);
    }

    /**
     * Busca una dirección y verifica que pertenezca al usuario indicado.
     *
     * @param userId identificador del usuario propietario
     * @param id     identificador de la direccion
     * @return la direccion encontrada
     * @throws ResourceNotFoundException si no existe o no pertenece al usuario
     */
    private Address findOwnAddress(Integer userId, Integer id) {
        requireUser(userId);

        var address = addressRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("No existe la direccion con el id: " + id));

        if (!address.getUser().getId().equals(userId)) {
            throw new ResourceNotFoundException(
                    "La direccion con Id: " + id + " no pertenece al usuario con id: " + userId);
        }

        return address;
    }

    /**
     * Carga el usuario o lanza una excepción si no existe.
     *
     * @param userId identificador del usuario
     * @return el usuario encontrado
     * @throws ResourceNotFoundException si el usuario no existe
     */
    private User requireUser(Integer userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado | Id: " + userId));
    }

    /**
     * Aplica los datos de una solicitud a una entidad de dirección.
     *
     * <p>Los campos de texto se recortan antes de persistirse.</p>
     *
     * @param address entidad cuyos atributos se actualizarán
     * @param request datos que se aplicarán a la entidad
     */
    private void setAttributes(Address address, AddressRequestDTO request) {
        address.setProvince(request.province().trim());
        address.setDepartment(request.department().trim());
        address.setDistrict(request.district().trim());
        address.setStreetAddress(request.streetAddress().trim());
    }

    /**
     * Convierte una entidad de dirección en su DTO de respuesta.
     *
     * @param ad entidad de dirección a convertir
     * @return DTO con los datos de la dirección
     */
    private AddressResponseDTO toResponse(Address ad) {
        return new AddressResponseDTO(
                ad.getId(),
                ad.getProvince(),
                ad.getDepartment(),
                ad.getDistrict(),
                ad.getStreetAddress());
    }
}
