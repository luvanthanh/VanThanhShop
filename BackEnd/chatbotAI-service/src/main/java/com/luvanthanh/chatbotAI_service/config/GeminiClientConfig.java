package com.luvanthanh.chatbotAI_service.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

import java.time.Duration;

@Configuration
public class GeminiClientConfig {
    @Bean
    RestClient geminiRestClient(RestClient.Builder builder,
                                @Value("${gemini.base-url}") String baseUrl,
                                @Value("${gemini.read-timeout-seconds}") int readTimeoutSeconds) {
        SimpleClientHttpRequestFactory requestFactory = new SimpleClientHttpRequestFactory();
        requestFactory.setConnectTimeout(Duration.ofSeconds(5));
        requestFactory.setReadTimeout(Duration.ofSeconds(readTimeoutSeconds));
        return builder.baseUrl(baseUrl).requestFactory(requestFactory).build();
    }
}
