package com.imilla.ecommerce.ecommerce_backend.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.imilla.ecommerce.ecommerce_backend.dto.request.SizeRequestDTO;
import com.imilla.ecommerce.ecommerce_backend.dto.response.SizeResponseDTO;
import com.imilla.ecommerce.ecommerce_backend.service.SizeService;

import jakarta.validation.Valid;
import lombok.AllArgsConstructor;

@RestController
@RequestMapping("/api/sizes")
@AllArgsConstructor
public class SizeController {

    private final SizeService sizeService;

    @GetMapping
    public ResponseEntity<List<SizeResponseDTO>> findAll() {
        return ResponseEntity.ok(sizeService.getAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<SizeResponseDTO> findById(@PathVariable Integer id) {
        return ResponseEntity.ok(sizeService.getById(id));
    }

    @PostMapping
    public ResponseEntity<SizeResponseDTO> create(@Valid @RequestBody SizeRequestDTO request) {
        var response = sizeService.create(request);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PutMapping ("/{id}")
    public ResponseEntity<SizeResponseDTO> update(@PathVariable Integer id, @Valid @RequestBody SizeRequestDTO request) {
        var response = sizeService.update(id, request);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Integer id) {
        sizeService.delete(id);
        return ResponseEntity.noContent().build();
    }

}
