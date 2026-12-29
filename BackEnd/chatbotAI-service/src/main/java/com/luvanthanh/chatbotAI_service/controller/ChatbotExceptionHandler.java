package com.luvanthanh.chatbotAI_service.controller;

import com.luvanthanh.chatbotAI_service.service.GeminiChatService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Map;

@RestControllerAdvice
public class ChatbotExceptionHandler {
    private static final Logger log = LoggerFactory.getLogger(ChatbotExceptionHandler.class);

    @ExceptionHandler(MethodArgumentNotValidException.class)
    ResponseEntity<Map<String, String>> invalidRequest(MethodArgumentNotValidException exception) {
        String message = exception.getBindingResult().getFieldErrors().stream()
                .findFirst().map(error -> error.getDefaultMessage()).orElse("Tin nhắn không hợp lệ.");
        return ResponseEntity.badRequest().body(Map.of("message", message));
    }

    @ExceptionHandler(IllegalStateException.class)
    ResponseEntity<Map<String, String>> missingConfiguration(IllegalStateException exception) {
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                .body(Map.of("message", exception.getMessage()));
    }

    @ExceptionHandler(GeminiChatService.GeminiApiException.class)
    ResponseEntity<Map<String, String>> geminiUnavailable(GeminiChatService.GeminiApiException exception) {
        Integer status = exception.getUpstreamStatus();
        log.warn("Gemini request failed; upstreamStatus={}", status == null ? "empty-response" : status);
        String message = switch (status == null ? 0 : status) {
            case 400 -> "Gemini không nhận request (HTTP 400). Kiểm tra GEMINI_MODEL và cấu hình request.";
            case 401, 403 -> "Gemini từ chối API key/quyền truy cập (HTTP " + status + "). Kiểm tra key và quyền Gemini API.";
            case 404 -> "Không tìm thấy model Gemini (HTTP 404). Kiểm tra GEMINI_MODEL.";
            case 429 -> "Gemini đã hết quota hoặc giới hạn lượt gọi (HTTP 429). Kiểm tra quota rồi thử lại.";
            case 502 -> "Chatbot không kết nối được Gemini. Kiểm tra mạng của container rồi thử lại.";
            case 504 -> "Gemini phản hồi quá lâu. Thử lại sau; timeout hiện được đặt là 90 giây.";
            case 0 -> "Gemini không trả về nội dung. Thử lại hoặc kiểm tra log chatbotai-service.";
            default -> "Gemini đang gặp lỗi upstream (HTTP " + status + "). Xem log chatbotai-service.";
        };
        HttpStatus responseStatus = Integer.valueOf(504).equals(status)
                ? HttpStatus.GATEWAY_TIMEOUT : HttpStatus.BAD_GATEWAY;
        return ResponseEntity.status(responseStatus)
                .body(Map.of("message", message));
    }
}
