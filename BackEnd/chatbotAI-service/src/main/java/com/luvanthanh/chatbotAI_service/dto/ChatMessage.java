package com.luvanthanh.chatbotAI_service.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ChatMessage(
        @NotBlank @Size(max = 1200) String role,
        @NotBlank @Size(max = 1200) String content
) {
}
