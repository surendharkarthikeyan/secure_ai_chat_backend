package com.secure_ai_chat.demo.service;

import com.secure_ai_chat.demo.model.ChatLog;
import com.secure_ai_chat.demo.repository.ChatLogRepository;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
public class ChatService {

    private final PiiRedactionService piiRedactionService;
    private final AiService aiService;
    private final OcrService ocrService;
    private final ChatLogRepository repository;

    public ChatService(PiiRedactionService piiRedactionService,
                       AiService aiService,
                       OcrService ocrService,
                       ChatLogRepository repository) {
        this.piiRedactionService = piiRedactionService;
        this.aiService = aiService;
        this.ocrService = ocrService;
        this.repository = repository;
    }

    public String processChat(String message, MultipartFile image) {

        StringBuilder finalSafeText = new StringBuilder();

        // 1️⃣ TEXT FLOW
        if (message != null && !message.isBlank()) {
            String redactedText = piiRedactionService.redact(message);
            finalSafeText.append(redactedText).append("\n");
        }

        // 2️⃣ IMAGE FLOW (OCR → REDACT)
        if (image != null && !image.isEmpty()) {
            String ocrText = ocrService.extractText(image);
            String redactedOcrText = piiRedactionService.redact(ocrText);
            finalSafeText.append(redactedOcrText);
        }

        if (finalSafeText.toString().isBlank()) {
            return "Please provide a valid message or image.";
        }

        System.out.println(finalSafeText.toString());
        // 3️⃣ AI CALL
        String aiReply = aiService.getResponse(finalSafeText.toString());

        // 4️⃣ SAVE TO DB
        ChatLog log = new ChatLog();
        log.setRedactedText(finalSafeText.toString());
        log.setAiResponse(aiReply);
        log.setHasImage(image != null);
        log.setRedactedImage(null); // Phase-1

        repository.save(log);

        return aiReply;
    }
}
