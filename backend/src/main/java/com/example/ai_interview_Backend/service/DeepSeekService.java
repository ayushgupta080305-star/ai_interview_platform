package com.example.ai_interview_Backend.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.Map;

/** Calls any OpenAI-compatible chat API (DeepSeek, Groq, ...). Configure it in application.properties. */
@Service
public class DeepSeekService {

    private final RestClient restClient;
    private final String model;

    public DeepSeekService(@Value("${deepseek.api-key}") String apiKey,
                           @Value("${deepseek.base-url}") String baseUrl,
                           @Value("${deepseek.model}") String model) {
        this.model = model;
        this.restClient = RestClient.builder()
                .baseUrl(baseUrl)
                .defaultHeader("Authorization", "Bearer " + apiKey)
                .build();
    }

    public String chat(List<Map<String, String>> messages) {
        Map<String, Object> body = Map.of("model", model, "messages", messages);

        Map<?, ?> res = restClient.post()
                .uri("/chat/completions")
                .contentType(MediaType.APPLICATION_JSON)
                .body(body)
                .retrieve()
                .body(Map.class);

        List<?> choices = (List<?>) res.get("choices");
        Map<?, ?> first = (Map<?, ?>) choices.get(0);
        Map<?, ?> message = (Map<?, ?>) first.get("message");
        return (String) message.get("content");
    }
}
