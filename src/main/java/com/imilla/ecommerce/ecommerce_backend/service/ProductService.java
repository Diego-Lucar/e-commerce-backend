package com.imilla.ecommerce.ecommerce_backend.service;

import java.io.IOException;
import java.util.Base64;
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
import com.imilla.ecommerce.ecommerce_backend.entity.Image;
import com.imilla.ecommerce.ecommerce_backend.entity.SubCategory;
import com.imilla.ecommerce.ecommerce_backend.exception.ResourceNotFoundException;
import com.imilla.ecommerce.ecommerce_backend.repository.CategoryRepository;
import com.imilla.ecommerce.ecommerce_backend.repository.ProductRepository;
import com.imilla.ecommerce.ecommerce_backend.repository.ImageRepository;
import com.imilla.ecommerce.ecommerce_backend.repository.SubCategoryRepository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;


/**
 * Servicio para gestionar los productos del catalogo.
 */
@Service
@AllArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;
    private final ImageRepository imageRepository;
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
        Product savedProduct = productRepository.save(p);
        for (MultipartFile file : request.images()) {
            saveImage(savedProduct, file);
        }
        return toResponse(savedProduct);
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
                variants,
                product.getImages().stream()
                                    .map(Image::getImagen)
                                    .toList()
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

    private void saveImage(Product product, MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("Cada archivo de imagen es obligatorio y no puede estar vacio");
        }

        String contentType = file.getContentType();
        if (!"image/jpeg".equals(contentType) && !"image/png".equals(contentType)) {
            throw new IllegalArgumentException("Solo se permiten imagenes JPG o PNG");
        }

        try {
            Image image = new Image();
            image.setImagen(Base64.getEncoder().encodeToString(file.getBytes()));
            image.setContentType(contentType);
            image.setProduct(product);
            imageRepository.save(image);
            product.getImages().add(image);
        } catch (IOException exception) {
            throw new IllegalStateException("No se pudo leer el archivo de imagen", exception);
        }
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
                ),
                product.getImages().stream()
                        .map(Image::getImagen)
                        .toList()
            );
    }
}
