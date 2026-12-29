package com.luvanthanh.chatbotAI_service.dto;

public record ProductSearchRequest(
        String keyword,
        String brand,
        Double maxPrice,
        Integer minRam,
        Integer minRom,
        Float minScreen,
        Float maxScreen,
        String color,
        Boolean inStockOnly
) {
}
