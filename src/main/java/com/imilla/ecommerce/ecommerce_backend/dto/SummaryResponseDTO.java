package com.imilla.ecommerce.ecommerce_backend.dto;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.List;

public record SummaryResponseDTO(
                Long totalCategory,
                Long totalSubCategories,
                CategoryMostProducts topCategory,
                List<ProductByCategory> productsByCategory,
                Long totalProducts,
                Long totalVariants,
                List<BestProductsSelling> bestProductsSelling,
                Long totalColor,
                String lastColorAdd,
                MostUsageColor mostUsageColor,
                Long totalSizes,
                MostSizeSelling mostSizeSelling,
                List<SizesForType> sizesForType

) {
        public record CategoryMostProducts(
                        String name,
                        Long total_products) {
        }

        public record ProductByCategory(
                        String category_name,
                        Long total_products) {
        }

        public record BestProductsSelling(
                String product_name,
                Long units_sold,
                BigDecimal total_revenue
        ){}
        public  record  MostUsageColor(
                String color_name,
                Long variant_total
        ){}
        public record  MostSizeSelling(
                String size_name,
                Long units_sold
        ){}
        public record  SizesForType(
                String size_type,
                Long total_sizes
        ){}
}
