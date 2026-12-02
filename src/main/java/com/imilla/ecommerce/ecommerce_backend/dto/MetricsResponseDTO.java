package com.imilla.ecommerce.ecommerce_backend.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record MetricsResponseDTO(
        TotalSales ventasTotales,
        TotalForStatus totalPorStatus,
        SalesProducts productosVendidos,
        AverageTicket ticketPromedio,
        List<DailySales> ventasDiarias,
        List<MostSalesProducts> productosMasVendidos,
        List<SalesForCategory> ventasPorCategorias
) {
    public record TotalSales(
            BigDecimal monto_total,
            Long numero_ventas
    ) {
    }

    public record TotalForStatus(
            Long en_preparacion,
            Long pendiente
    ) {
    }

    public record SalesProducts(
            Long total_productos,
            String producto_top
    ) {
    }

    public record AverageTicket(
            BigDecimal ticket_promedio
    ) {
    }

    public record DailySales(
            LocalDate fecha,
            Long numero_ventas,
            BigDecimal monto_total_vendido
    ) {
    }

    public record MostSalesProducts(
            String nombre_producto,
            BigDecimal monto_vendido
    ) {
    }
    public  record SalesForCategory(
            String categoria,
            BigDecimal porcentaje_venta
    ){}
}
