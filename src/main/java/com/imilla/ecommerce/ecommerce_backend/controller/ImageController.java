package com.imilla.ecommerce.ecommerce_backend.controller;

import java.time.Duration;
import java.util.Arrays;
import java.util.List;

import org.springframework.http.CacheControl;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.imilla.ecommerce.ecommerce_backend.dto.request.ImageRequestDTO;
import com.imilla.ecommerce.ecommerce_backend.dto.response.ImageContentDTO;
import com.imilla.ecommerce.ecommerce_backend.dto.response.ImageResponseDTO;
import com.imilla.ecommerce.ecommerce_backend.service.ImageService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/images")
public class ImageController {

  /**
   * Las imagenes son inmutables en la practica: si cambian, cambia el ETag.
   * Se permite cache publica para que el navegador no vuelva a pedirlas.
   */
  private static final CacheControl IMAGE_CACHE =
      CacheControl.maxAge(Duration.ofDays(30)).cachePublic();

  private final ImageService imageService;

  public ImageController(ImageService imageService) {
    this.imageService = imageService;
  }

  @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
  public ResponseEntity<ImageResponseDTO> create(@Valid @ModelAttribute ImageRequestDTO request) {
    ImageResponseDTO response = imageService.create(request);
    return ResponseEntity.status(HttpStatus.CREATED).body(response);
  }

  @GetMapping
  public ResponseEntity<List<ImageResponseDTO>> getAll() {
    List<ImageResponseDTO> response = imageService.getAll();
    return ResponseEntity.ok(response);
  }

  @GetMapping("/{id}")
  public ResponseEntity<ImageResponseDTO> getById(@PathVariable() Integer id) {
    ImageResponseDTO response = imageService.getById(id);
    return ResponseEntity.ok(response);
  }

  /**
   * Sirve el contenido binario de una imagen con su {@code Content-Type} real.
   *
   * <p>
   * Es el endpoint que consume Angular en los {@code <img src="...">} del
   * catalogo. Al responder bytes en lugar de base64 dentro de un JSON, el
   * navegador puede cachear la imagen y descargarla solo cuando se muestra.
   * Soporta peticiones condicionales mediante {@code If-None-Match}.
   * </p>
   *
   * @param id          identificador de la imagen
   * @param ifNoneMatch ETag enviado por el navegador en una peticion previa
   * @return bytes de la imagen, o 304 si el cliente ya tiene la version vigente
   */
  @GetMapping("/{id}/content")
  public ResponseEntity<byte[]> getContent(
      @PathVariable Integer id,
      @RequestHeader(value = HttpHeaders.IF_NONE_MATCH, required = false) String ifNoneMatch) {

    ImageContentDTO content = imageService.getContent(id);
    String etag = buildEtag(content.data());

    if (etag.equals(ifNoneMatch)) {
      return ResponseEntity.status(HttpStatus.NOT_MODIFIED)
          .eTag(etag)
          .cacheControl(IMAGE_CACHE)
          .build();
    }

    return ResponseEntity.ok()
        .contentType(MediaType.parseMediaType(content.contentType()))
        .cacheControl(IMAGE_CACHE)
        .eTag(etag)
        .body(content.data());
  }

  @PutMapping(value = "/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
  public ResponseEntity<ImageResponseDTO> update(@PathVariable() Integer id,
      @Valid @ModelAttribute ImageRequestDTO request) {
    ImageResponseDTO response = imageService.update(id, request);
    return ResponseEntity.ok(response);
  }

  @DeleteMapping("/{id}")
  public ResponseEntity<Void> delete(@PathVariable() Integer id) {
    imageService.delete(id);
    return ResponseEntity.noContent().build();
  }

  /**
   * Construye un ETag estable a partir del contenido de la imagen.
   *
   * @param data bytes de la imagen
   * @return ETag entre comillas, listo para la cabecera
   */
  private static String buildEtag(byte[] data) {
    return "\"" + data.length + "-" + Integer.toHexString(Arrays.hashCode(data)) + "\"";
  }
}
