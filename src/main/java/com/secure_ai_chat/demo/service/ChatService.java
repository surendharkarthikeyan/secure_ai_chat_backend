package com.secure_ai_chat.demo.service;

import com.secure_ai_chat.demo.model.ChatLog;
import com.secure_ai_chat.demo.model.ChatSession;
import com.secure_ai_chat.demo.repository.ChatLogRepository;
import com.secure_ai_chat.demo.repository.ChatSessionRepository;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
public class ChatService {

    private final PiiRedactionService piiRedactionService;
    private final AiService aiService;
    private final OcrService ocrService;
    private final ChatLogRepository chatLogRepository;
    private final ChatSessionRepository chatSessionRepository;

    public ChatService(
            PiiRedactionService piiRedactionService,
            AiService aiService,
            OcrService ocrService,
            ChatLogRepository chatLogRepository,
            ChatSessionRepository chatSessionRepository
    ) {
        this.piiRedactionService = piiRedactionService;
        this.aiService = aiService;
        this.ocrService = ocrService;
        this.chatLogRepository = chatLogRepository;
        this.chatSessionRepository = chatSessionRepository;
    }

    /**
     * Core chat processing logic
     * - Accepts chatId, text, image
     * - OCR + PII redaction
     * - Sends safe text to AI
     * - Stores chat log in DB
     */
    public String processChat(Long chatId, String message, MultipartFile image) {

        ChatSession session = chatSessionRepository.findById(chatId)
                .orElseThrow(() -> new RuntimeException("Chat session not found"));

        StringBuilder actualText = new StringBuilder();
        StringBuilder redactedText = new StringBuilder();

        byte[] imageBytes = null;

        // -------- TEXT HANDLING --------
        if (message != null && !message.isBlank()) {
            actualText.append(message).append("\n");
            redactedText.append(piiRedactionService.redact(message)).append("\n");
        }

        // -------- IMAGE HANDLING --------
        if (image != null && !image.isEmpty()) {
            try {
                imageBytes = image.getBytes();
            } catch (Exception e) {
                e.printStackTrace();
            }

            String ocrText = ocrService.extractText(image);

            if (ocrText != null && !ocrText.isBlank()) {
                actualText.append(ocrText).append("\n");
                redactedText.append(
                        piiRedactionService.redact(ocrText)
                ).append("\n");
            }
        }

        // -------- VALIDATION --------
        if (redactedText.toString().isBlank()) {
            return "Please provide a valid message or image.";
        }

        // -------- AI CALL --------
        String aiResponse = aiService.getResponse(redactedText.toString());

        // -------- SAVE TO DB --------
        ChatLog log = new ChatLog();
        log.setChatSession(session);
        log.setActualText(actualText.toString());
        log.setRedactedText(redactedText.toString());
        log.setAiResponse(aiResponse);
        log.setImageGiven(imageBytes != null);
        log.setImageData(imageBytes);

        chatLogRepository.save(log);

        return aiResponse;
    }
}
