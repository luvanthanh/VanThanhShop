package com.luvanthanh.chatbotAI_service.controller;

import com.luvanthanh.chatbotAI_service.dto.ChatRequest;
import com.luvanthanh.chatbotAI_service.dto.ChatResponse;
import com.luvanthanh.chatbotAI_service.service.ChatbotService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/chatbot")
public class ChatbotController {
    private final ChatbotService chatbotService;

    public ChatbotController(ChatbotService chatbotService) {
        this.chatbotService = chatbotService;
    }

    @PostMapping("/message")
    public ChatResponse chat(@Valid @RequestBody ChatRequest request) {
        return chatbotService.chat(request);
    }
}
