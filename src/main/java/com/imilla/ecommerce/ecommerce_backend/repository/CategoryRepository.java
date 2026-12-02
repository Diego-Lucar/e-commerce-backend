package com.imilla.ecommerce.ecommerce_backend.repository;

import com.imilla.ecommerce.ecommerce_backend.dto.SummaryResponseDTO;
import org.springframework.data.jpa.repository.JpaRepository;

import com.imilla.ecommerce.ecommerce_backend.entity.Category;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;


public interface CategoryRepository extends JpaRepository<Category, Integer> {

    @Query(value = "SELECT COUNT(*) FROM category", nativeQuery = true)
    long countCategories();

    @Query(value = "SELECT COUNT(*) FROM sub_category", nativeQuery = true)
    long countSubCategories();

    @Query(value = """
                SELECT c.name AS name, COUNT(p.id) AS total_products
                FROM category c
                JOIN products p ON p.category_id = c.id
                GROUP BY c.id, c.name
                ORDER BY total_products DESC
                LIMIT 1
            """, nativeQuery = true)
    Optional<SummaryResponseDTO.CategoryMostProducts> finCategoryMostProducts();

    @Query(value = """
            SELECT c.name AS category_name, COUNT(p.id) AS total_products
            FROM category c
            LEFT JOIN products p ON p.category_id = c.id
            GROUP BY c.id, c.name
            ORDER BY total_products DESC;
            """, nativeQuery = true)
    List<SummaryResponseDTO.ProductByCategory> getProductByCategory();

}