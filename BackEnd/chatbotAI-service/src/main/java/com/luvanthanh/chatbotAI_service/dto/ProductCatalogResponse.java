package com.luvanthanh.chatbotAI_service.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record ProductCatalogResponse(List<ProductDto> data) {
}
