package com.imilla.ecommerce.ecommerce_backend.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.imilla.ecommerce.ecommerce_backend.dto.request.SizeRequestDTO;
import com.imilla.ecommerce.ecommerce_backend.dto.response.SizeResponseDTO;
import com.imilla.ecommerce.ecommerce_backend.entity.Size;
import com.imilla.ecommerce.ecommerce_backend.exception.ResourceNotFoundException;
import com.imilla.ecommerce.ecommerce_backend.repository.SizeRepository;

import lombok.AllArgsConstructor;

/**
 * Servicio para la gestión de tallas del sistema.
 *
 * <p>Proporciona operaciones CRUD para administrar tallas asociadas a los
 * productos.</p>
 */
@Service
@AllArgsConstructor
public class SizeService {

  private final SizeRepository sizeRepository;

  /**
   * Crea una nueva talla en el sistema.
   *
   * <p>El nombre de la talla se recorta antes de persistirse.</p>
   *
   * @param request datos de la talla a crear
   * @return la talla creada con su identificador generado
   */
  @Transactional
  public SizeResponseDTO create(SizeRequestDTO request) {
    var size = new Size();
    setAttributes(size, request);

    return toResponse(sizeRepository.save(size));
  }

  /**
   * Obtiene todas las tallas registradas.
   *
   * @return lista de tallas existentes
   */
  @Transactional(readOnly = true)
  public List<SizeResponseDTO> getAll() {
    return sizeRepository.findAll().stream().map(this::toResponse).toList();
  }

  /**
   * Obtiene una talla por su identificador.
   *
   * @param id identificador de la talla a buscar
   * @return la talla encontrada
   * @throws ResourceNotFoundException si no existe una talla con el identificador indicado
   */
  @Transactional(readOnly = true)
  public SizeResponseDTO getById(Integer id) {
    return toResponse(findSizeOrException(id));
  }

  /**
   * Actualiza una talla existente.
   *
   * <p>El nombre de la talla se recorta antes de persistirse.</p>
   *
   * @param id identificador de la talla a actualizar
   * @param request nuevos datos de la talla
   * @return la talla actualizada
   * @throws ResourceNotFoundException si no existe una talla con el identificador indicado
   */
  @Transactional
  public SizeResponseDTO update(Integer id, SizeRequestDTO request) {
    var size = findSizeOrException(id);
    setAttributes(size, request);
    return toResponse(sizeRepository.save(size));
  }

  /**
   * Elimina una talla por su identificador.
   *
   * @param id identificador de la talla a eliminar
   * @throws ResourceNotFoundException si no existe una talla con el identificador indicado
   */
  @Transactional
  public void delete(Integer id) {
    validExistence(id);
    sizeRepository.deleteById(id);
  }

  /**
   * Busca una entidad {@link Size} por su identificador.
   *
   * @param id identificador de la talla a buscar
   * @return la entidad encontrada
   * @throws ResourceNotFoundException si no existe una talla con el identificador indicado
   */
  private Size findSizeOrException(Integer id) {
    return sizeRepository.findById(id).orElseThrow(
        () -> new ResourceNotFoundException("No se encontro la talla con el id: " + id));
  }

  /**
   * Verifica que exista una talla con el identificador indicado.
   *
   * @param id identificador de la talla a verificar
   * @throws ResourceNotFoundException si no existe una talla con el identificador indicado
   */
  private void validExistence(Integer id) {
    if (!sizeRepository.existsById(id)) {
      throw new ResourceNotFoundException("No se encontro la talla con el id: " + id);
    }
  }

  /**
   * Aplica los datos de una solicitud a una entidad de talla.
   *
   * @param size entidad cuyos atributos se actualizarán
   * @param request datos que se aplicarán a la entidad
   */
  private void setAttributes(Size size, SizeRequestDTO request) {
    size.setName(request.name().trim());
    size.setType(request.type());
  }

  /**
   * Convierte una entidad de talla en su DTO de respuesta.
   *
   * @param size entidad de talla a convertir
   * @return DTO con los datos de la talla
   */
  private SizeResponseDTO toResponse(Size size) {
    return new SizeResponseDTO(size.getId(), size.getName(), size.getType());
  }

}
