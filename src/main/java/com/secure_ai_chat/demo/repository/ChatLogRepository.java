package com.secure_ai_chat.demo.repository;

import com.secure_ai_chat.demo.model.ChatLog;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ChatLogRepository extends JpaRepository<ChatLog, Long> {
}
