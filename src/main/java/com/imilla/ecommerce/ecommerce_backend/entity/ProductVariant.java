package com.imilla.ecommerce.ecommerce_backend.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "product_variant", uniqueConstraints = {
        @UniqueConstraint(
                name = "uk_product_color_talla",
                columnNames = {"product_id", "color_id", "talla_id"})
})
public class ProductVariant {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_id")
    private Product product;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "color_id")
    private Color color;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "talla_id")
    private Size size;

    @Column(nullable = false)
    private Integer stock;

    /**
     * Unidades reservadas por pedidos en estado PENDIENTE.
     * No descuenta el stock real; disponibles = stock - reservedStock.
     */
    @Column(nullable = false)
    private Integer reservedStock = 0;

    /** Control de concurrencia optimista para reservas simultaneas. */
    @Version
    @Column(nullable = false)
    private Integer version;

    @Column(nullable = false)
    private Integer minStock;

    /**
     * Unidades que se pueden vender ahora mismo.
     *
     * @return stock fisico menos lo reservado por pedidos pendientes
     */
    @Transient
    public Integer getAvailableStock() {
        if (stock == null || reservedStock == null) {
            return 0;
        }
        return stock - reservedStock;
    }
}
