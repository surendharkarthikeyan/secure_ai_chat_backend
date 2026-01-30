package com.secure_ai_chat.demo.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "secure_chat_log")
public class ChatLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "actual_text", columnDefinition = "TEXT")
    private String actualText;

    // 🔥 STORE IMAGE HERE
    @Lob
    @Column(name = "image_data", columnDefinition = "LONGBLOB")
    private byte[] imageData;

    @Column(name = "image_given", nullable = false)
    private boolean imageGiven;

    @Column(name = "redacted_text", columnDefinition = "TEXT", nullable = false)
    private String redactedText;

    @Column(name = "ai_response", columnDefinition = "TEXT", nullable = false)
    private String aiResponse;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    @ManyToOne
    @JoinColumn(name = "chat_id", nullable = false)
    private ChatSession chatSession;


    public ChatSession getChatSession() {
        return chatSession;
    }

    public void setChatSession(ChatSession chatSession) {
        this.chatSession = chatSession;
    }

    // Getters & Setters
    public Long getId() { return id; }

    public String getActualText() { return actualText; }
    public void setActualText(String actualText) { this.actualText = actualText; }

    public byte[] getImageData() { return imageData; }
    public void setImageData(byte[] imageData) { this.imageData = imageData; }

    public boolean isImageGiven() { return imageGiven; }
    public void setImageGiven(boolean imageGiven) { this.imageGiven = imageGiven; }

    public String getRedactedText() { return redactedText; }
    public void setRedactedText(String redactedText) { this.redactedText = redactedText; }

    public String getAiResponse() { return aiResponse; }
    public void setAiResponse(String aiResponse) { this.aiResponse = aiResponse; }

    public LocalDateTime getCreatedAt() { return createdAt; }
}
