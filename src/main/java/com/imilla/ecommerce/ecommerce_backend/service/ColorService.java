package com.imilla.ecommerce.ecommerce_backend.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.imilla.ecommerce.ecommerce_backend.dto.request.ColorRequestDTO;
import com.imilla.ecommerce.ecommerce_backend.dto.response.ColorResponseDTO;
import com.imilla.ecommerce.ecommerce_backend.entity.Color;
import com.imilla.ecommerce.ecommerce_backend.exception.ResourceNotFoundException;
import com.imilla.ecommerce.ecommerce_backend.repository.ColorRepository;

import lombok.AllArgsConstructor;

/**
 * Servicio para la gestion de colores del sistema.
 *
 * <p>
 * Proporciona operaciones CRUD para administrar colores
 * utilizados en las variantes de productos.
 * </p>
 */
@Service
@AllArgsConstructor 
public class ColorService {

    private final ColorRepository colorRepository;

    /**
     * Crea un nuevo color en el sistema.
     *
     * <p>
     * El codigo hexadecimal se convierte automaticamente a mayusculas
     * y se eliminan espacios en blanco del nombre y del codigo.
     * </p>
     *
     * @param request datos del color a crear
     * @return el color creado con su ID generado
     */
    @Transactional
    public ColorResponseDTO create(ColorRequestDTO request) {
        var c = new Color();
        setAttributes(c, request);

        return toResponse(colorRepository.save(c));
    }

    /**
     * Obtiene la lista de todos los colores registrados.
     *
     * @return lista de colores existentes en el sistema
     */
    @Transactional(readOnly = true)
    public List<ColorResponseDTO> getAll() {
        return colorRepository.findAll().stream()
                .map(this::toResponse)
                .toList();
    }

    /**
     * Obtiene un color por su identificador.
     *
     * @param id identificador unico del color
     * @return el color encontrado
     * @throws ResourceNotFoundException si no se encuentra el color con el ID proporcionado
     */
    @Transactional(readOnly = true)
    public ColorResponseDTO getById(Integer id) {
        return toResponse(findColorOrException(id));
    }

    /**
     * Actualiza los datos de un color existente.
     *
     * <p>
     * El codigo hexadecimal se convierte automaticamente a mayusculas
     * y se eliminan espacios en blanco del nombre y del codigo.
     * </p>
     *
     * @param id      identificador del color a actualizar
     * @param request nuevos datos del color
     * @return el color actualizado
     * @throws ResourceNotFoundException si no se encuentra el color con el ID proporcionado
     */
    @Transactional
    public ColorResponseDTO update(Integer id, ColorRequestDTO request) {

        var color = findColorOrException(id);
        setAttributes(color, request);
        return toResponse(colorRepository.save(color));
    }

    /**
     * Elimina un color por su identificador.
     *
     * @param id identificador del color a eliminar
     * @throws ResourceNotFoundException si no se encuentra el color con el ID proporcionado
     */
    @Transactional
    public void delete(Integer id) {
        validateExists(id);
        colorRepository.deleteById(id);
    }

    /**
     * Busca una entidad {@link Color} por su identificador.
     *
     * @param id identificador del color a buscar
     * @return la entidad encontrada
     * @throws ResourceNotFoundException si no se encuentra el color con el ID proporcionado
     */
    private Color findColorOrException(Integer id) {
        return colorRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("No se encontró el color con id: " + id));
    }

    /**
     * Verifica que exista un color con el identificador indicado.
     *
     * @param id identificador del color a verificar
     * @throws ResourceNotFoundException si no se encuentra el color con el ID proporcionado
     */
    private void validateExists(Integer id) {
        if (!colorRepository.existsById(id)) {
            throw new ResourceNotFoundException("No se encontró el color con id: " + id);
        }
    }

    /**
     * Establece los atributos de una entidad {@link Color} a partir de una solicitud.
     *
     * <p>El nombre se recorta y el código hexadecimal se recorta y normaliza a
     * mayúsculas.</p>
     *
     * @param color entidad cuyos atributos se actualizarán
     * @param request datos que se aplicarán a la entidad
     */
    private void setAttributes(Color color, ColorRequestDTO request) {
        color.setName(request.name().trim());
        color.setCodigoHex(request.codigoHex().trim().toUpperCase());
    }

    /**
     * Convierte una entidad Color a su DTO de respuesta.
     *
     * @param color entidad a convertir
     * @return DTO con los datos del color
     */
    private ColorResponseDTO toResponse(Color color) {
        return new ColorResponseDTO(
                color.getId(),
                color.getName(),
                color.getCodigoHex());
    }
}