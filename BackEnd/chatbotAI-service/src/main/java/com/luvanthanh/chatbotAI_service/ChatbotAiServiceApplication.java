package com.luvanthanh.chatbotAI_service;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

@SpringBootApplication
@EnableFeignClients
public class ChatbotAiServiceApplication {

	public static void main(String[] args) {
		SpringApplication.run(ChatbotAiServiceApplication.class, args);
	}

}
