package Myproject.product_service.request;

import java.math.BigDecimal;

public record ProductSearchRequest(
        String keyword,
        String brand,
        BigDecimal maxPrice,
        Integer minRam,
        Integer minRom,
        Float minScreen,
        Float maxScreen,
        String color,
        Boolean inStockOnly
) {
}
