package com.luvanthanh.chatbotAI_service.service;

import com.luvanthanh.chatbotAI_service.dto.ChatRequest;
import com.luvanthanh.chatbotAI_service.dto.ChatResponse;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ChatbotService {
    private final GeminiChatService geminiChatService;

    public ChatbotService(GeminiChatService geminiChatService) {
        this.geminiChatService = geminiChatService;
    }

    public ChatResponse chat(ChatRequest request) {
        String answer = geminiChatService.reply(request.message(), request.history());
        return new ChatResponse(answer, List.of());
    }
}
