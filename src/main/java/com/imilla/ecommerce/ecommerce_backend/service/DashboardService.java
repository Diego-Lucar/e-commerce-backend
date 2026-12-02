package com.imilla.ecommerce.ecommerce_backend.service;

import com.imilla.ecommerce.ecommerce_backend.dto.MetricsResponseDTO;
import com.imilla.ecommerce.ecommerce_backend.dto.SummaryResponseDTO;
import com.imilla.ecommerce.ecommerce_backend.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class DashboardService {
    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;
    private final ColorRepository colorRepository;
    private final SizeRepository sizeRepository;
    private final OrderRepository orderRepository;


    public SummaryResponseDTO getSummaryDates() {
        long totalCategories = categoryRepository.countCategories();
        long totalSubcategories = categoryRepository.countSubCategories();
        SummaryResponseDTO.CategoryMostProducts topCategory = categoryRepository
                .finCategoryMostProducts().orElse(null);
        List<SummaryResponseDTO.ProductByCategory> productByCategories = categoryRepository
                .getProductByCategory();
        long totalProducts = productRepository.countProducts();
        long totalVariants = productRepository.countVariants();
        List<SummaryResponseDTO.BestProductsSelling> bestProductsSelling = productRepository
                .getBestProductsSelling();
        long totalColors = colorRepository.countColors();
        String lastColorAdd = colorRepository.lastColorAdd();
        SummaryResponseDTO.MostUsageColor mostUsageColor = colorRepository.getMostUsageColor().orElse(null);
        SummaryResponseDTO.MostSizeSelling mostSizeSelling = sizeRepository.getMostSizeSelling();
        List<SummaryResponseDTO.SizesForType> sizesForType = sizeRepository.getSizesForType();

        return new SummaryResponseDTO(
                totalCategories,
                totalSubcategories,
                topCategory,
                productByCategories,
                totalProducts,
                totalVariants,
                bestProductsSelling,
                totalColors,
                lastColorAdd,
                mostUsageColor,
                sizeRepository.count(),
                mostSizeSelling,
                sizesForType


        );
    }

    public MetricsResponseDTO getMetrics() {
        MetricsResponseDTO.TotalSales total_ventas = orderRepository.getTotalSales();
        MetricsResponseDTO.TotalForStatus total_por_status = orderRepository.getTotalForStatus();
        MetricsResponseDTO.SalesProducts productos_vendidos = orderRepository.getSalesProducts();
        MetricsResponseDTO.AverageTicket average_ticket = orderRepository.getAverageTicket();
        List<MetricsResponseDTO.DailySales> dailySales = orderRepository.getDailySales();
        List<MetricsResponseDTO.MostSalesProducts> mostSalesProducts = orderRepository.getMostSalesProducts();
        List<MetricsResponseDTO.SalesForCategory> salesForCategory = orderRepository.getSalesForCategory();
        return new MetricsResponseDTO(
                total_ventas,
                total_por_status,
                productos_vendidos,
                average_ticket,
                dailySales,
                mostSalesProducts,
                salesForCategory
        );
    }
}
