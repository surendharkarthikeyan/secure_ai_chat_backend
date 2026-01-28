package com.secure_ai_chat.demo.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class AiService {

    @Value("${gemini.api.url}")
    private String geminiApiUrl;

    @Value("${gemini.api.key}")
    private String geminiApiKey;

    private final RestTemplate restTemplate = new RestTemplate();
    private final ObjectMapper objectMapper = new ObjectMapper();

    public String getResponse(String safeText) {

        try {
            // ===============================
            // 1️⃣ Build Request Body
            // ===============================
            Map<String, Object> textPart = new HashMap<>();
            textPart.put("text", safeText);

            Map<String, Object> content = new HashMap<>();
            content.put("parts", List.of(textPart));

            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("contents", List.of(content));

            // ===============================
            // 2️⃣ Headers
            // ===============================
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.set("x-goog-api-key", geminiApiKey);

            HttpEntity<Map<String, Object>> requestEntity =
                    new HttpEntity<>(requestBody, headers);

            // ===============================
            // 3️⃣ Call Gemini API
            // ===============================
            ResponseEntity<String> responseEntity =
                    restTemplate.postForEntity(
                            geminiApiUrl,
                            requestEntity,
                            String.class
                    );

            // ===============================
            // 4️⃣ Parse Gemini Response
            // ===============================
            JsonNode root = objectMapper.readTree(responseEntity.getBody());

            return root
                    .path("candidates")
                    .get(0)
                    .path("content")
                    .path("parts")
                    .get(0)
                    .path("text")
                    .asText();

        } catch (Exception e) {
            e.printStackTrace();
            return "Error communicating with Gemini AI.";
        }
    }
}
