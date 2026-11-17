package com.imilla.ecommerce.ecommerce_backend.service;

import java.io.IOException;
import java.util.Base64;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.imilla.ecommerce.ecommerce_backend.dto.request.ImageRequestDTO;
import com.imilla.ecommerce.ecommerce_backend.dto.response.ImageContentDTO;
import com.imilla.ecommerce.ecommerce_backend.dto.response.ImageResponseDTO;
import com.imilla.ecommerce.ecommerce_backend.entity.Image;
import com.imilla.ecommerce.ecommerce_backend.entity.Product;
import com.imilla.ecommerce.ecommerce_backend.exception.ResourceNotFoundException;
import com.imilla.ecommerce.ecommerce_backend.repository.ImageRepository;
import com.imilla.ecommerce.ecommerce_backend.repository.ProductRepository;
import com.imilla.ecommerce.ecommerce_backend.util.ImageValidator;

/**
 * Servicio para gestionar las imagenes del catalogo.
 *
 * <p>
 * Las imagenes se almacenan en la base de datos como base64. Para el catalogo
 * se exponen solo sus identificadores y los bytes se sirven aparte desde
 * {@link #getContent(Integer)}, de modo que el navegador pueda cachearlos.
 * </p>
 */
@Service
public class ImageService {

    private final ImageRepository imageRepository;
    private final ProductRepository productRepository;

    public ImageService(ImageRepository imageRepository, ProductRepository productRepository) {
        this.imageRepository = imageRepository;
        this.productRepository = productRepository;
    }

    /**
     * Crea una imagen asociada a un producto.
     *
     * @param request archivo e identificador del producto
     * @return imagen creada con su contenido en base64
     * @throws IllegalArgumentException si el archivo esta vacio o su tipo no esta permitido
     * @throws ResourceNotFoundException si el producto no existe
     */
    @Transactional
    public ImageResponseDTO create(ImageRequestDTO request) {
        String contentType = ImageValidator.validate(request.file());

        Product product = findProductOrException(request.productId());

        try {
            byte[] bytes = request.file().getBytes();
            String base64 = Base64.getEncoder().encodeToString(bytes);
            var image = new Image();
            setAttributes(image, product, base64, contentType);
            Image savedImage = imageRepository.save(image);
            return toResponse(savedImage);
        } catch (IOException e) {
            throw new IllegalStateException("No se pudo leer el archivo de imagen", e);
        }
    }

    /**
     * Obtiene todas las imagenes registradas.
     *
     * @return lista de imagenes con su contenido en base64
     */
    @Transactional(readOnly = true)
    public List<ImageResponseDTO> getAll() {
        List<Image> images = imageRepository.findAll();
        return images.stream().map(this::toResponse).toList();
    }

    /**
     * Obtiene una imagen por su identificador.
     *
     * @param id identificador de la imagen
     * @return imagen con su contenido en base64
     * @throws ResourceNotFoundException si la imagen no existe
     */
    @Transactional(readOnly = true)
    public ImageResponseDTO getById(Integer id) {
        Image image = findImageOrException(id);
        return toResponse(image);
    }

    /**
     * Recupera los bytes de una imagen para servirla como recurso binario.
     *
     * <p>
     * Decodifica el base64 almacenado en la base de datos y devuelve el tipo
     * MIME original, de modo que el controlador pueda responder con el
     * {@code Content-Type} correcto y el navegador pueda cachear la imagen.
     * </p>
     *
     * @param id identificador de la imagen
     * @return bytes de la imagen junto con su tipo MIME
     * @throws ResourceNotFoundException si la imagen no existe
     */
    @Transactional(readOnly = true)
    public ImageContentDTO getContent(Integer id) {
        Image image = findImageOrException(id);
        return new ImageContentDTO(
                Base64.getDecoder().decode(image.getImagen()),
                image.getContentType());
    }

    /**
     * Reemplaza el contenido de una imagen existente.
     *
     * @param id      identificador de la imagen
     * @param request nuevo archivo e identificador del producto
     * @return imagen actualizada
     * @throws IllegalArgumentException si el archivo esta vacio o su tipo no esta permitido
     * @throws ResourceNotFoundException si la imagen o el producto no existen
     */
    @Transactional
    public ImageResponseDTO update(Integer id, ImageRequestDTO request) {
        Image image = findImageOrException(id);

        String contentType = ImageValidator.validate(request.file());

        Product product = findProductOrException(request.productId());

        try {
            byte[] bytes = request.file().getBytes();
            String base64 = Base64.getEncoder().encodeToString(bytes);
            setAttributes(image, product, base64, contentType);
            Image savedImage = imageRepository.save(image);
            return toResponse(savedImage);
        } catch (IOException e) {
            throw new IllegalStateException("No se pudo leer el archivo de imagen", e);
        }
    }

    /**
     * Elimina una imagen por su identificador.
     *
     * @param id identificador de la imagen
     * @throws ResourceNotFoundException si la imagen no existe
     */
    @Transactional
    public void delete(Integer id) {
        Image image = findImageOrException(id);
        imageRepository.delete(image);
    }

    //----------------------- MÉTODOS AUXILIARES ----------------------------------------------//

    private void setAttributes(Image image, Product product, String base64, String contentType) {
        image.setContentType(contentType);
        image.setImagen(base64);
        image.setProduct(product);
    }

    private Product findProductOrException(Integer id) {
        return productRepository.findById(id).orElseThrow(
                () -> new ResourceNotFoundException("El producto no fue encontrado")
        );
    }

    private Image findImageOrException(Integer id) {
        return imageRepository.findById(id).orElseThrow(
                () -> new ResourceNotFoundException("La imagen no fue encontrada")
        );
    }

    private ImageResponseDTO toResponse(Image image) {
        return new ImageResponseDTO(
                image.getId(),
                image.getImagen(),
                image.getContentType(),
                image.getProduct().getId());

    }
}
