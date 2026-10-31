package com.imilla.ecommerce.ecommerce_backend.service;

import java.util.List;
import java.util.Objects;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.imilla.ecommerce.ecommerce_backend.dto.request.SubCategoryRequestDTO;
import com.imilla.ecommerce.ecommerce_backend.dto.response.SubCategoryResponseDTO;
import com.imilla.ecommerce.ecommerce_backend.entity.Category;
import com.imilla.ecommerce.ecommerce_backend.entity.SubCategory;
import com.imilla.ecommerce.ecommerce_backend.exception.ResourceNotFoundException;
import com.imilla.ecommerce.ecommerce_backend.repository.CategoryRepository;
import com.imilla.ecommerce.ecommerce_backend.repository.SubCategoryRepository;

import lombok.RequiredArgsConstructor;

/**
 * Servicio para gestionar las subcategorias de una categoria.
 */
@Service
@RequiredArgsConstructor
public class SubCategoryService {

  private final CategoryRepository categoryRepository;
  private final SubCategoryRepository subCategoryRepository;

  /**
   * Obtiene todas las subcategorias asociadas a una categoria.
   *
   * @param categoryId identificador de la categoria
   * @return lista de subcategorias de la categoria indicada
   * @throws ResourceNotFoundException si la categoria no existe
   */
  @Transactional(readOnly = true)
  public List<SubCategoryResponseDTO> findByCategoryId(Integer categoryId) {
    if (!categoryRepository.existsById(categoryId)) {
      throw new ResourceNotFoundException("No se encontro la categoria con id: " + categoryId);
    }
    return subCategoryRepository.findByCategoryId(categoryId)
        .stream()
        .map(this::toResponse)
        .toList();
  }

  /**
   * Crea una nueva subcategoria dentro de una categoria.
   *
   * @param categoryId identificador de la categoria padre
   * @param request datos de la subcategoria a crear
   * @return subcategoria creada
   * @throws ResourceNotFoundException si la categoria no existe
   */
  @Transactional
  public SubCategoryResponseDTO create(Integer categoryId, SubCategoryRequestDTO request) {
    var category = findCategoryOrException(categoryId);
    var subCategory = new SubCategory();

    setAttributes(subCategory, request);
    subCategory.setCategory(category);

    return toResponse(subCategoryRepository.save(subCategory));
  }

  /**
   * Actualiza una subcategoria existente dentro de una categoria.
   *
   * @param categoryId identificador de la categoria padre
   * @param subCategoryId identificador de la subcategoria a actualizar
   * @param request nuevos datos de la subcategoria
   * @return subcategoria actualizada
   * @throws ResourceNotFoundException si la categoria o subcategoria no existe,
   *                                   o si la subcategoria no pertenece a la categoria indicada
   */
  @Transactional
  public SubCategoryResponseDTO update(Integer categoryId, Integer subCategoryId,
      SubCategoryRequestDTO request) {
    var category = findCategoryOrException(categoryId);
    var subCategory = findSubCategoryOrException(subCategoryId);

    validateBelongsToCategory(subCategory, category);
    setAttributes(subCategory, request);

    return toResponse(subCategoryRepository.save(subCategory));
  }

  /**
   * Elimina una subcategoria de una categoria.
   *
   * @param categoryId identificador de la categoria padre
   * @param subCategoryId identificador de la subcategoria a eliminar
   * @throws ResourceNotFoundException si la categoria o subcategoria no existe,
   *                                   o si la subcategoria no pertenece a la categoria indicada
   */
  @Transactional
  public void delete(Integer categoryId, Integer subCategoryId) {
    var category = findCategoryOrException(categoryId);
    var subCategory = findSubCategoryOrException(subCategoryId);

    validateBelongsToCategory(subCategory, category);

    subCategoryRepository.delete(subCategory);
  }

  /**
   * Busca una categoria por su identificador.
   *
   * @param categoryId identificador de la categoria a buscar
   * @return categoria encontrada
   * @throws ResourceNotFoundException si la categoria no existe
   */
  private Category findCategoryOrException(Integer categoryId) {
    return categoryRepository.findById(categoryId).orElseThrow(
        () -> new ResourceNotFoundException("No se encontro la categoria con id: " + categoryId));
  }

  /**
   * Busca una subcategoria por su identificador.
   *
   * @param subCategoryId identificador de la subcategoria a buscar
   * @return subcategoria encontrada
   * @throws ResourceNotFoundException si la subcategoria no existe
   */
  private SubCategory findSubCategoryOrException(Integer subCategoryId) {
    return subCategoryRepository.findById(subCategoryId).orElseThrow(
        () -> new ResourceNotFoundException("No se encontro la subcategoria con id: " + subCategoryId));
  }

  /**
   * Aplica los datos de la peticion sobre la entidad.
   *
   * @param subCategory entidad a modificar
   * @param request datos de entrada con el nombre normalizado
   */
  private void setAttributes(SubCategory subCategory, SubCategoryRequestDTO request) {
    subCategory.setName(request.name().trim());
  }

  /**
   * Valida que la subcategoria pertenezca a la categoria indicada.
   *
   * @param subCategory subcategoria a validar
   * @param category categoria padre esperada
   * @throws ResourceNotFoundException si la subcategoria no pertenece a la categoria indicada
   */
  private void validateBelongsToCategory(SubCategory subCategory, Category category) {
    if (subCategory.getCategory() == null
        || !Objects.equals(category.getId(), subCategory.getCategory().getId())) {
      throw new ResourceNotFoundException("Subcategoría no encontrada en la categoría indicada");
    }
  }

  /**
   * Convierte una entidad {@code SubCategory} a su DTO de respuesta.
   *
   * @param subCategory entidad a convertir
   * @return DTO con los datos publicos de la subcategoria
   */
  private SubCategoryResponseDTO toResponse(SubCategory subCategory) {
    if (subCategory == null) {
      return null;
    }
    return new SubCategoryResponseDTO(subCategory.getId(), subCategory.getName());
  }

}
