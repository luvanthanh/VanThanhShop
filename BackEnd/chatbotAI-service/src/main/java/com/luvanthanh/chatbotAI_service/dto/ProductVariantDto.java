package com.luvanthanh.chatbotAI_service.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record ProductVariantDto(
        Integer productRam,
        Integer productRom,
        String productColor,
        Double productPrice,
        Integer productStockQuantity
) {
}
