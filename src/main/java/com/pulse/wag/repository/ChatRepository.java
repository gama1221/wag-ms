package com.pulse.wag.repository;

import com.pulse.wag.model.ChatMessage;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface ChatRepository
        extends JpaRepository<ChatMessage, UUID> {
}
