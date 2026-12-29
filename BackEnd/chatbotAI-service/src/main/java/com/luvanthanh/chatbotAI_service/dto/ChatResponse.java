package com.luvanthanh.chatbotAI_service.dto;

import java.util.List;

public record ChatResponse(String reply, List<ProductDto> products) {
}
