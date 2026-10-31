package com.imilla.ecommerce.ecommerce_backend.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.imilla.ecommerce.ecommerce_backend.dto.request.ProductRequestDTO;
import com.imilla.ecommerce.ecommerce_backend.dto.response.ProductResponseDTO;
import com.imilla.ecommerce.ecommerce_backend.dto.response.ProductResponseDTO.categoryInfo;
import com.imilla.ecommerce.ecommerce_backend.dto.response.ProductResponseDTO.subCategoryInfo;
import com.imilla.ecommerce.ecommerce_backend.entity.Category;
import com.imilla.ecommerce.ecommerce_backend.entity.Product;
import com.imilla.ecommerce.ecommerce_backend.entity.SubCategory;
import com.imilla.ecommerce.ecommerce_backend.exception.ResourceNotFoundException;
import com.imilla.ecommerce.ecommerce_backend.repository.CategoryRepository;
import com.imilla.ecommerce.ecommerce_backend.repository.ProductRepository;
import com.imilla.ecommerce.ecommerce_backend.repository.SubCategoryRepository;

import jakarta.transaction.Transactional;

/**
 * Servicio para gestionar los productos del catalogo.
 */
@Service
public class ProductService {

  private final ProductRepository productRepository;
  private final SubCategoryRepository subCategoryRepository;
  private final CategoryRepository categoryRepository;

  /**
   * Crea una instancia del servicio con sus dependencias.
   *
   * @param productRepository repositorio de productos
   * @param subCategoryRepository repositorio de subcategorias
   */
  public ProductService(ProductRepository productRepository, SubCategoryRepository subCategoryRepository,CategoryRepository categoryRepository) {
    this.productRepository = productRepository;
    this.subCategoryRepository = subCategoryRepository;
    this.categoryRepository = categoryRepository;
  }

  /**
   * Crea un nuevo producto asociado a una subcategoria.
   *
   * @param request datos del producto a crear
   * @return producto creado
   * @throws ResourceNotFoundException si la subcategoria no existe
   */

  @Transactional 
  public ProductResponseDTO create(ProductRequestDTO request) {
    Category category = categoryRepository.findById(request.categoryId()).orElseThrow(()
    -> new ResourceNotFoundException("Categoria no encontrada"));
    SubCategory subCategory = getSubCategory(request.subCategoryId(), category.getId());
    
    var p = new Product();
    p.setName(request.name().trim());
    p.setDescription(request.description().trim());
    p.setPrice(request.price());
    p.setCategory(category);
    p.setSubCategory(subCategory);

    return toResponse(productRepository.save(p));

  }

  /**
   * Obtiene todos los productos del catalogo.
   *
   * @return lista de productos existentes
   */
  public List<ProductResponseDTO> getAll() {
    return productRepository.findAll().stream().map(this::toResponse).toList();
  }

  /**
   * Obtiene un producto por su identificador.
   *
   * @param id identificador unico del producto
   * @return producto encontrado
   * @throws ResourceNotFoundException si el producto no existe
   */
  public ProductResponseDTO getById(Integer id) {
    Product product = productRepository.findById(id).orElseThrow(()->
            new ResourceNotFoundException("Produto no encontrado"));
            return toResponse(product);
  }

  /**
   * Actualiza los datos de un producto existente.
   *
   * @param id identificador del producto a actualizar
   * @param request nuevos datos del producto
   * @return producto actualizado
   * @throws ResourceNotFoundException si el producto o la subcategoria no existe
   */
  @Transactional
  public ProductResponseDTO update(Integer id, ProductRequestDTO request) {

    Product product = productRepository.findById(id)
        .orElseThrow(() -> new ResourceNotFoundException("Producto no encontrado"));
    Category category = categoryRepository.findById(request.categoryId())
        .orElseThrow(() -> new ResourceNotFoundException("Categoria no encontrada"));
    SubCategory subCategory = getSubCategory(
            request.subCategoryId(),
            category.getId());

    product.setName(request.name().trim());
    product.setDescription(request.description().trim());
    product.setPrice(request.price());
    product.setCategory(category);
    product.setSubCategory(subCategory);
    Product updatedProduct = productRepository.save(product);
    return toResponse(updatedProduct);
  }

  /**
   * Elimina un producto por su identificador.
   *
   * @param id identificador del producto a eliminar
   * @throws ResourceNotFoundException si el producto no existe
   */
  @Transactional
  public void delete(Integer id) {
    Product product = productRepository.findById(id)
        .orElseThrow(() -> new ResourceNotFoundException("Producto no encontrado"));
    productRepository.delete(product);
  }


   /**
   * Busca a una subcategoria y comprueb que pertenezca a la categorai seleccionada
   */

  private SubCategory getSubCategory(Integer subCategoryId, Integer categoryId) {
    if (subCategoryId == null){
      return null;
    }
    boolean belongsToCategory = subCategoryRepository.existsByAndCategoryId(subCategoryId, categoryId);
    if (!belongsToCategory){
      throw new ResourceNotFoundException("La subcategoria no existe o no pertenece  la categoria seleccionada");
    }
    return subCategoryRepository.findById(subCategoryId).orElseThrow(
            ()-> new ResourceNotFoundException("Subcategoria no encontrada"));
  }

  /**
   * Convierte una entidad {@code Product} a su DTO de respuesta.
   *
   * @param product entidad a convertir
   * @return DTO con los datos publicos del producto
   */
  private ProductResponseDTO toResponse(Product product) {
    return new ProductResponseDTO(
      product.getId(),
      product.getName(),
      product.getDescription(),
      product.getPrice(),
      product.getSubCategory() != null
            ? new ProductResponseDTO.subCategoryInfo(
                product.getSubCategory().getId(),
                product.getSubCategory().getName()
            )
            : null,
      new ProductResponseDTO.categoryInfo(
            product.getCategory().getId(),
            product.getCategory().getName()
        )
    );
  }
}
