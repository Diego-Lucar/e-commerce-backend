package com.imilla.ecommerce.ecommerce_backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.imilla.ecommerce.ecommerce_backend.entity.Category;


public interface CategoryRepository extends JpaRepository<Category,Integer>{

  
}