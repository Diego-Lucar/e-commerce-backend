package com.imilla.ecommerce.ecommerce_backend.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.imilla.ecommerce.ecommerce_backend.entity.Address;


public interface AddressRepository extends JpaRepository<Address, Integer>{

    List<Address> findByUserId(Integer userId);
  
}