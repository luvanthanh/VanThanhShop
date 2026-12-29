package com.luvanthanh.chatbotAI_service.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.List;

public record ChatRequest(
        @NotBlank(message = "Tin nhắn không được để trống")
        @Size(max = 1200, message = "Tin nhắn tối đa 1200 ký tự")
        String message,
        @Size(max = 12, message = "Lịch sử chat tối đa 12 tin nhắn")
        List<@Valid ChatMessage> history
) {
}
