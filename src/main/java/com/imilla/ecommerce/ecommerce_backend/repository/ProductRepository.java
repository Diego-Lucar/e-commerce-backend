package com.imilla.ecommerce.ecommerce_backend.repository;

import java.util.List;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import com.imilla.ecommerce.ecommerce_backend.entity.Product;

public interface ProductRepository extends JpaRepository<Product, Integer> {

    /**
     * Recupera el catalogo completo con sus imagenes y clasificacion ya cargadas.
     *
     * <p>
     * El {@code EntityGraph} evita el problema N+1: sin el, cada producto
     * dispararia una consulta adicional para {@code images} y dos mas para
     * {@code category} y {@code subCategory}.
     * </p>
     *
     * @return productos ordenados por nombre ascendente
     */
    @EntityGraph(attributePaths = {"images", "category", "subCategory"})
    List<Product> findAllByOrderByNameAsc();
}
