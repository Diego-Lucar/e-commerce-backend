package com.imilla.ecommerce.ecommerce_backend.service;

import java.util.List;

import com.imilla.ecommerce.ecommerce_backend.dto.response.ProductDetailsResponseDTO;
import com.imilla.ecommerce.ecommerce_backend.dto.response.ProductVariantResponseDTO;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import com.imilla.ecommerce.ecommerce_backend.dto.request.ProductRequestDTO;
import com.imilla.ecommerce.ecommerce_backend.dto.response.ProductResponseDTO;
import com.imilla.ecommerce.ecommerce_backend.entity.Category;
import com.imilla.ecommerce.ecommerce_backend.entity.Product;
import com.imilla.ecommerce.ecommerce_backend.entity.SubCategory;
import com.imilla.ecommerce.ecommerce_backend.exception.ResourceNotFoundException;
import com.imilla.ecommerce.ecommerce_backend.repository.CategoryRepository;
import com.imilla.ecommerce.ecommerce_backend.repository.ProductRepository;
import com.imilla.ecommerce.ecommerce_backend.repository.SubCategoryRepository;
import org.springframework.transaction.annotation.Transactional;


/**
 * Servicio para gestionar los productos del catalogo.
 */
@Service
@AllArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;
    private final SubCategoryRepository subCategoryRepository;
    private final CategoryRepository categoryRepository;
    private final ProductVariantService variantService;

    /**
     * Crea un nuevo producto asociado a una subcategoria.
     *
     * @param request datos del producto a crear
     * @return producto creado
     * @throws ResourceNotFoundException si la subcategoria no existe
     */
    @Transactional
    public ProductResponseDTO create(ProductRequestDTO request) {
        Category category = findCategoryOrException(request.categoryId());
        SubCategory subCategory = getSubCategory(request.subCategoryId(), category.getId());

        var p = new Product();
        setAttributes(p, category, subCategory, request);
        return toResponse(productRepository.save(p));
    }

    /**
     * Obtiene todos los productos del catalogo.
     *
     * @return lista de productos existentes
     */
    @Transactional(readOnly = true)
    public Page<ProductResponseDTO> getAll(Pageable pageable) {
        return productRepository.findAll(pageable).map(this::toResponse);
    }

    /**
     * Obtiene un producto por su identificador.
     *
     * @param id identificador unico del producto
     * @return producto encontrado
     * @throws ResourceNotFoundException si el producto no existe
     */
    @Transactional(readOnly = true)
    public ProductResponseDTO getById(Integer id) {
        Product product = findProductOrException(id);
        return toResponse(product);
    }

    /**
     * Obtiene los detalles de un producto por su identificador.
     *
     * @param productId identificador unico del producto
     * @return detalles del producto encontrado
     * @throws ResourceNotFoundException si el producto no existe
     */
    @Transactional(readOnly = true)
    public ProductDetailsResponseDTO getDetailById(Integer productId){
        var product = findProductOrException(productId);
        List<ProductVariantResponseDTO> variants = variantService.getAllVariants(productId);
        return new ProductDetailsResponseDTO(
                product.getId(),
                product.getName(),
                product.getDescription(),
                product.getPrice(),
                new ProductDetailsResponseDTO.CategoryInfo(
                        product.getCategory().getId(),
                        product.getCategory().getName()
                ),
                product.getSubCategory() != null ?
                        new ProductDetailsResponseDTO.SubCategoryInfo(
                                product.getSubCategory().getId(),
                                product.getSubCategory().getName()
                        )
                        : null,
                variants
        );
    }

    /**
     * Actualiza los datos de un producto existente.
     *
     * @param productId identificador del producto a actualizar
     * @param request   nuevos datos del producto
     * @return producto actualizado
     * @throws ResourceNotFoundException si el producto o la subcategoria no existe
     */
    @Transactional
    public ProductResponseDTO update(Integer productId, ProductRequestDTO request) {

        Product product = findProductOrException(productId);
        Category category = findCategoryOrException(request.categoryId());
        SubCategory subCategory = getSubCategory(
                request.subCategoryId(),
                category.getId());

        setAttributes(product, category, subCategory, request);
        Product updatedProduct = productRepository.save(product);
        return toResponse(updatedProduct);
    }

    /**
     * Elimina un producto por su identificador.
     *
     * @param productId identificador del producto a eliminar
     * @throws ResourceNotFoundException si el producto no existe
     */
    @Transactional
    public void delete(Integer productId) {
        Product product = findProductOrException(productId);
        productRepository.delete(product);
    }

    //----------------------- MÉTODOS AUXILIARES ----------------------------------------------//

    /**
     * Busca a una subCategoria y comprueba que pertenezca a la categoria seleccionada
     */
    private SubCategory getSubCategory(Integer subCategoryId, Integer categoryId) {
        if (subCategoryId == null) {
            return null;
        }
        boolean belongsToCategory = subCategoryRepository.existsByAndCategoryId(subCategoryId, categoryId);
        if (!belongsToCategory) {
            throw new ResourceNotFoundException("La subcategoria no existe o no pertenece  la categoria seleccionada");
        }
        return subCategoryRepository.findById(subCategoryId).orElseThrow(
                () -> new ResourceNotFoundException("Subcategoria no encontrada"));
    }

    private Product findProductOrException(Integer id) {
        return productRepository.findById(id).orElseThrow(
                () -> new ResourceNotFoundException("Producto con el ID: " + id + " no encontrado")
        );
    }

    private Category findCategoryOrException(Integer id) {
        return categoryRepository.findById(id).orElseThrow(
                () -> new ResourceNotFoundException("Categoria con el ID: " + id + " no encontrada")
        );
    }

    private void setAttributes(Product product, Category category, SubCategory subCategory, ProductRequestDTO request) {
        product.setName(request.name().trim());
        product.setDescription(request.description().trim());
        product.setPrice(request.price());
        product.setCategory(category);
        product.setSubCategory(subCategory);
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
