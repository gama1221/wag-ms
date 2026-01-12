package com.pulse.wag.controllers;

import com.pulse.wag.model.ChatMessage;
import com.pulse.wag.repository.ChatRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.time.Instant;
import java.util.UUID;

@RestController
@RequestMapping("/api/messages")
public class MessageController {

    private final ChatRepository chatRepository;
    private final SimpMessagingTemplate messagingTemplate;

    public MessageController(ChatRepository chatRepository, SimpMessagingTemplate messagingTemplate) {
        this.chatRepository = chatRepository;
        this.messagingTemplate = messagingTemplate;
    }

    @PutMapping("/{messageId}")
    public ResponseEntity<ChatMessage> editMessage(
            @PathVariable UUID messageId,
            @RequestBody EditMessageRequest request,
            Principal principal) {
        
        ChatMessage message = chatRepository.findById(messageId)
                .orElseThrow(() -> new RuntimeException("Message not found"));

        // Only sender can edit their own messages
        if (!message.getSender().equals(principal.getName())) {
            return ResponseEntity.status(403).build();
        }

        // Don't allow editing deleted messages
        if (message.isDeleted()) {
            return ResponseEntity.badRequest().build();
        }

        message.setContent(request.content());
        message.setEdited(true);
        message.setEditedAt(Instant.now());
        chatRepository.save(message);

        // Notify both sender and receiver
        messagingTemplate.convertAndSendToUser(
                message.getSender(),
                "/queue/message-updated",
                message
        );
        messagingTemplate.convertAndSendToUser(
                message.getReceiver(),
                "/queue/message-updated",
                message
        );

        return ResponseEntity.ok(message);
    }

    @DeleteMapping("/{messageId}")
    public ResponseEntity<Void> deleteMessage(
            @PathVariable UUID messageId,
            Principal principal) {
        
        ChatMessage message = chatRepository.findById(messageId)
                .orElseThrow(() -> new RuntimeException("Message not found"));

        // Only sender can delete their own messages
        if (!message.getSender().equals(principal.getName())) {
            return ResponseEntity.status(403).build();
        }

        // Soft delete - mark as deleted instead of removing
        message.setDeleted(true);
        message.setContent("This message was deleted");
        chatRepository.save(message);

        // Notify both sender and receiver
        messagingTemplate.convertAndSendToUser(
                message.getSender(),
                "/queue/message-updated",
                message
        );
        messagingTemplate.convertAndSendToUser(
                message.getReceiver(),
                "/queue/message-updated",
                message
        );

        return ResponseEntity.ok().build();
    }

    @PostMapping("/forward")
    public ResponseEntity<ChatMessage> forwardMessage(
            @RequestBody ForwardMessageRequest request,
            Principal principal) {
        
        ChatMessage originalMessage = chatRepository.findById(request.messageId())
                .orElseThrow(() -> new RuntimeException("Message not found"));

        // Create new message with forwarded content
        ChatMessage forwardedMessage = new ChatMessage();
        forwardedMessage.setSender(principal.getName());
        forwardedMessage.setReceiver(request.receiver());
        forwardedMessage.setContent(originalMessage.getContent());
        forwardedMessage.setTimestamp(Instant.now());
        forwardedMessage.setForwardedFrom(originalMessage.getSender());
        
        chatRepository.save(forwardedMessage);

        // Send to receiver
        messagingTemplate.convertAndSendToUser(
                request.receiver(),
                "/queue/messages",
                forwardedMessage
        );

        // Send confirmation to sender (so they see it in their chat if they're viewing that conversation)
        messagingTemplate.convertAndSendToUser(
                principal.getName(),
                "/queue/messages",
                forwardedMessage
        );

        // Also refresh contacts for both users
        return ResponseEntity.ok(forwardedMessage);
    }

    public record EditMessageRequest(String content) {}
    
    public record ForwardMessageRequest(UUID messageId, String receiver) {}
}

