package com.imilla.ecommerce.ecommerce_backend.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter 
@Setter 
@Entity
@NoArgsConstructor 
@Table(name = "address")
public class Address {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id" , nullable = false)
    private User user;

    @Column(nullable = false, length = 30)
    private String province;

    @Column(nullable = false, length = 30)
    private String department;

    @Column(nullable = false, length = 30)
    private String district;

    @Column(nullable = false, length = 150)
    private String streetAddress;
}
