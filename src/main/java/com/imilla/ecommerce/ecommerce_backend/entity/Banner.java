package com.imilla.ecommerce.ecommerce_backend.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;

@Data
@Entity
@Table(name = "banners")
public class Banner {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Integer id;

  @Column(nullable = false, columnDefinition = "text")
  private String banner;

  @Column(nullable = false)
  private String contentType;

  @Column(columnDefinition = "text")
  private String mobileBanner;

  private Boolean active;
}