package com.imilla.ecommerce.ecommerce_backend.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.imilla.ecommerce.ecommerce_backend.entity.SubCategory;

public interface SubCategoryRepository extends JpaRepository<SubCategory,Integer> {
    
    List<SubCategory> findByCategoryId(Integer categoryId);

    /**
     * Busca una subcategoria por su identificador comprobando que pertenezca
     * a la categoria indicada.
     *
     * @param id         identificador de la subcategoria
     * @param categoryId identificador de la categoria a la que debe pertenecer
     * @return la subcategoria encontrada, o vacio si no existe o no pertenece
     *         a la categoria
     */
    Optional<SubCategory> findByIdAndCategoryId(Integer id, Integer categoryId);

}
