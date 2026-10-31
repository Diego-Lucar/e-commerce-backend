package com.imilla.ecommerce.ecommerce_backend.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.imilla.ecommerce.ecommerce_backend.dto.request.ColorRequestDTO;
import com.imilla.ecommerce.ecommerce_backend.dto.response.ColorResponseDTO;
import com.imilla.ecommerce.ecommerce_backend.service.ColorService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;


@RestController
@RequestMapping("/api/colors")
@RequiredArgsConstructor
public class ColorController {

    private final ColorService colorService;

    @GetMapping
    public ResponseEntity<List<ColorResponseDTO>> findAll() {
        return ResponseEntity.ok(colorService.getAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<ColorResponseDTO> findById(@PathVariable Integer id) {
        return ResponseEntity.ok(colorService.getById(id));
    }

    @PostMapping
    public ResponseEntity<ColorResponseDTO> create(@Valid @RequestBody ColorRequestDTO request) {
        ColorResponseDTO response = colorService.create(request);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PutMapping ("/{id}")
    public ResponseEntity<ColorResponseDTO> update(@PathVariable Integer id,@Valid @RequestBody ColorRequestDTO request){
        ColorResponseDTO response = colorService.update(id, request);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Integer id) {
        colorService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
