package com.luvanthanh.chatbotAI_service.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.luvanthanh.chatbotAI_service.dto.ChatMessage;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.net.SocketTimeoutException;
import java.util.List;

@Service
public class GeminiChatService {
    private static final int MAX_HISTORY_MESSAGES = 4;
    private static final int MAX_HISTORY_CHARS = 500;

    private static final String SYSTEM_INSTRUCTION = """
            You are the friendly Vietnamese chat assistant for VanThanhShop.
            Reply in Vietnamese, clearly and concisely. Aim for 1-2 short sentences unless the user asks for details.
            You can answer general questions and help users think through phone choices.
            Do not claim current prices, stock, or exact product specifications because no live catalog is connected.
            If asked for current store-specific information you do not have, say so plainly.
            Never ask for passwords, payment details, or other sensitive personal information.
            """;

    private final RestClient restClient;
    private final ObjectMapper objectMapper;
    private final String apiKey;
    private final String model;
    private final int maxOutputTokens;

    public GeminiChatService(RestClient geminiRestClient,
                             ObjectMapper objectMapper,
                             @Value("${gemini.api-key}") String apiKey,
                             @Value("${gemini.model}") String model,
                             @Value("${gemini.max-output-tokens}") int maxOutputTokens) {
        this.restClient = geminiRestClient;
        this.objectMapper = objectMapper;
        this.apiKey = apiKey;
        this.model = model;
        this.maxOutputTokens = maxOutputTokens;
    }

    public String reply(String message, List<ChatMessage> history) {
        if (apiKey == null || apiKey.isBlank()) {
            throw new IllegalStateException("Chatbot chưa được cấu hình GEMINI_API_KEY.");
        }

        ObjectNode payload = objectMapper.createObjectNode();
        payload.putObject("systemInstruction").putArray("parts").addObject().put("text", SYSTEM_INSTRUCTION);
        ArrayNode contents = payload.putArray("contents");
        if (history != null) {
            history.stream().skip(Math.max(0, history.size() - MAX_HISTORY_MESSAGES))
                    .forEach(item -> addHistory(contents, item));
        }
        contents.addObject().put("role", "user").putArray("parts").addObject().put("text", message);

        ObjectNode generationConfig = payload.putObject("generationConfig");
        generationConfig.put("temperature", 0.5);
        generationConfig.put("maxOutputTokens", maxOutputTokens);

        JsonNode response;
        try {
            response = restClient.post()
                    .uri("/v1beta/models/{model}:generateContent", model)
                    .header("x-goog-api-key", apiKey)
                    .body(payload)
                    .retrieve()
                    .onStatus(HttpStatusCode::isError, (request, clientResponse) -> {
                        throw new GeminiApiException(clientResponse.getStatusCode().value());
                    })
                    .body(JsonNode.class);
        } catch (GeminiApiException exception) {
            throw exception;
        } catch (RestClientException exception) {
            int status = hasCause(exception, SocketTimeoutException.class) ? 504 : 502;
            throw new GeminiApiException(status);
        }

        String text = response == null ? "" : response.path("candidates").path(0)
                .path("content").path("parts").path(0).path("text").asText("").trim();
        if (text.isBlank()) throw new GeminiApiException("Gemini không trả về nội dung câu trả lời.");
        return text;
    }

    private void addHistory(ArrayNode contents, ChatMessage item) {
        if (item == null || item.content() == null || item.content().isBlank()) return;
        String role = "assistant".equalsIgnoreCase(item.role()) ? "model" : "user";
        contents.addObject().put("role", role).putArray("parts").addObject()
                .put("text", item.content().substring(0, Math.min(item.content().length(), MAX_HISTORY_CHARS)));
    }

    private boolean hasCause(Throwable error, Class<? extends Throwable> causeType) {
        Throwable current = error;
        while (current != null) {
            if (causeType.isInstance(current)) return true;
            current = current.getCause();
        }
        return false;
    }

    public static class GeminiApiException extends RuntimeException {
        private final Integer upstreamStatus;

        public GeminiApiException(String message) {
            super(message);
            this.upstreamStatus = null;
        }

        public GeminiApiException(int upstreamStatus) {
            super("Gemini API returned HTTP " + upstreamStatus);
            this.upstreamStatus = upstreamStatus;
        }

        public Integer getUpstreamStatus() {
            return upstreamStatus;
        }
    }
}
