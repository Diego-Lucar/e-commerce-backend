package com.imilla.ecommerce.ecommerce_backend.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.imilla.ecommerce.ecommerce_backend.dto.request.ProductVariantRequestDTO;
import com.imilla.ecommerce.ecommerce_backend.dto.response.ProductVariantResponseDTO;
import com.imilla.ecommerce.ecommerce_backend.dto.response.ProductVariantResponseDTO.ColorInfo;
import com.imilla.ecommerce.ecommerce_backend.dto.response.ProductVariantResponseDTO.SizeInfo;
import com.imilla.ecommerce.ecommerce_backend.entity.Color;
import com.imilla.ecommerce.ecommerce_backend.entity.Product;
import com.imilla.ecommerce.ecommerce_backend.entity.ProductVariant;
import com.imilla.ecommerce.ecommerce_backend.entity.Size;
import com.imilla.ecommerce.ecommerce_backend.exception.ResourceNotFoundException;
import com.imilla.ecommerce.ecommerce_backend.repository.ColorRepository;
import com.imilla.ecommerce.ecommerce_backend.repository.ProductRepository;
import com.imilla.ecommerce.ecommerce_backend.repository.ProductVariantRepository;
import com.imilla.ecommerce.ecommerce_backend.repository.SizeRepository;

import lombok.RequiredArgsConstructor;

/**
 * Servicio para gestionar las variantes de un producto.
 */
@Service
@RequiredArgsConstructor
public class ProductVariantService {

  private final ProductVariantRepository productVariantRepository;
  private final ProductRepository productRepository;
  private final ColorRepository colorRepository;
  private final SizeRepository sizeRepository;

  /**
   * Crea una nueva variante dentro de un producto.
   *
   * @param productId identificador del producto padre
   * @param request datos de la variante a crear
   * @return variante creada con su informacion de color y talla
   * @throws ResourceNotFoundException si el producto, color o talla no existe
   * @throws IllegalArgumentException si la combinacion de color y talla ya existe para el producto
   */
  @Transactional
  public ProductVariantResponseDTO create(Integer productId, ProductVariantRequestDTO request) {

    Product product = findProductOrException(productId);

    if (productVariantRepository.existsByProductIdAndColorIdAndSizeId(productId, request.colorId(), request.sizeId())) {
      throw new IllegalArgumentException("Combinacion de color y talla ya existe para este producto");
    }

    var v = new ProductVariant();
    v.setProduct(product);
    v.setColor(findColorOrException(request.colorId()));
    v.setSize(findSizeOrException(request.sizeId()));
    v.setStock(request.stock());
    v.setMinStock(request.minStock());

    return toResponse(productVariantRepository.save(v));
  }

  /**
   * Obtiene todas las variantes de un producto.
   *
   * @param productId identificador del producto padre
   * @return lista de variantes del producto indicado
   * @throws ResourceNotFoundException si el producto no existe
   */
  @Transactional(readOnly = true)
  public List<ProductVariantResponseDTO> getAllVariants(Integer productId) {
    findProductOrException(productId);
    return productVariantRepository.findByProductId(productId).stream()
        .map(this::toResponse).toList();
  }

  /**
   * Obtiene una variante por su identificador dentro de un producto.
   *
   * @param productId identificador del producto padre
   * @param variantId identificador de la variante
   * @return variante encontrada
   * @throws ResourceNotFoundException si el producto no existe o la variante no pertenece al producto
   */
  @Transactional(readOnly = true)
  public ProductVariantResponseDTO getVariantId(Integer productId, Integer variantId) {
    return toResponse(findVariantOrException(productId, variantId));
  }

  /**
   * Actualiza una variante existente dentro de un producto.
   *
   * @param productId identificador del producto padre
   * @param variantId identificador de la variante a actualizar
   * @param request nuevos datos de la variante
   * @return variante actualizada
   * @throws ResourceNotFoundException si el producto, variante, color o talla no existe,
   *                                   o si la variante no pertenece al producto indicado
   * @throws IllegalArgumentException si la nueva combinacion de color y talla ya existe en otra variante
   */
  @Transactional
  public ProductVariantResponseDTO update(Integer productId, Integer variantId, ProductVariantRequestDTO request) {
    ProductVariant variant = findVariantOrException(productId, variantId);

    if (productVariantRepository.existsByProductIdAndColorIdAndSizeIdAndIdNot(
        productId, request.colorId(), request.sizeId(), variantId)) {
      throw new IllegalArgumentException("Combinacion de color y talla ya existe para este producto");
    }

    variant.setColor(findColorOrException(request.colorId()));
    variant.setSize(findSizeOrException(request.sizeId()));
    variant.setStock(request.stock());
    variant.setMinStock(request.minStock());

    return toResponse(productVariantRepository.save(variant));
  }

  /**
   * Elimina una variante de un producto.
   *
   * @param productId identificador del producto padre
   * @param variantId identificador de la variante a eliminar
   * @throws ResourceNotFoundException si el producto no existe o la variante no pertenece al producto
   */
  @Transactional
  public void deleteVariant(Integer productId, Integer variantId) {
    productVariantRepository.delete(findVariantOrException(productId, variantId));
  }

  /**
   * Busca un producto por su identificador.
   *
   * @param productId identificador del producto a buscar
   * @return producto encontrado
   * @throws ResourceNotFoundException si el producto no existe
   */
  private Product findProductOrException(Integer productId) {
    return productRepository.findById(productId)
        .orElseThrow(() -> new ResourceNotFoundException("Producto no encontrado con id: " + productId));
  }

  /**
   * Busca una variante por su identificador validando que pertenezca al producto indicado.
   *
   * @param productId identificador del producto padre
   * @param variantId identificador de la variante a buscar
   * @return variante encontrada
   * @throws ResourceNotFoundException si la variante no existe o no pertenece al producto indicado
   */
  private ProductVariant findVariantOrException(Integer productId, Integer variantId) {
    return productVariantRepository.findByIdAndProductId(variantId, productId)
        .orElseThrow(() -> new ResourceNotFoundException(
            "Variante no encontrada con id: " + variantId + " para el producto con id: " + productId));
  }

  /**
   * Busca un color por su identificador.
   *
   * @param colorId identificador del color a buscar
   * @return color encontrado
   * @throws ResourceNotFoundException si el color no existe
   */
  private Color findColorOrException(Integer colorId) {
    return colorRepository.findById(colorId)
        .orElseThrow(() -> new ResourceNotFoundException("Color no encontrado con id: " + colorId));
  }

  /**
   * Busca una talla por su identificador.
   *
   * @param sizeId identificador de la talla a buscar
   * @return talla encontrada
   * @throws ResourceNotFoundException si la talla no existe
   */
  private Size findSizeOrException(Integer sizeId) {
    return sizeRepository.findById(sizeId)
        .orElseThrow(() -> new ResourceNotFoundException("Talla no encontrada con id: " + sizeId));
  }

  /**
   * Convierte una entidad {@code ProductVariant} a su DTO de respuesta enriquecido.
   *
   * @param variant entidad a convertir
   * @return DTO con los datos de la variante, color y talla
   */
  private ProductVariantResponseDTO toResponse(ProductVariant variant) {
    return new ProductVariantResponseDTO(
        variant.getId(),
        variant.getProduct().getId(),
        new ColorInfo(variant.getColor().getId(), variant.getColor().getName(), variant.getColor().getCodigoHex()),
        new SizeInfo(variant.getSize().getId(), variant.getSize().getName(), variant.getSize().getType()),
        variant.getStock(),
        variant.getAvailableStock(),
        variant.getMinStock());
  }
}
