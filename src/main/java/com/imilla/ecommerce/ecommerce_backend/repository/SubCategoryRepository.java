package com.imilla.ecommerce.ecommerce_backend.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.imilla.ecommerce.ecommerce_backend.entity.SubCategory;

public interface SubCategoryRepository extends JpaRepository<SubCategory,Integer> {
    
    List<SubCategory> findByCategoryId(Integer categoryId);
    boolean existsByAndCategoryId(
    Integer subCategoryId,
    Integer getSubCategoryId);

}
