package com.luvanthanh.chatbotAI_service.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record ProductDto(
        Integer productId,
        String productBrand,
        String productName,
        Float productScreenSize,
        String productDescription,
        String productImageThumbnail,
        List<ProductVariantDto> productVariantResponses
) {
}
