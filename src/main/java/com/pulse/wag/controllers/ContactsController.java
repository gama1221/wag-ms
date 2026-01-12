package com.pulse.wag.controllers;

import com.pulse.wag.model.ChatMessage;
import com.pulse.wag.model.User;
import com.pulse.wag.repository.ChatRepository;
import com.pulse.wag.repository.UserRepository;
import com.pulse.wag.service.OnlineUserService;
import com.pulse.wag.service.UnreadMessageService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.security.Principal;
import java.time.Instant;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api")
public class ContactsController {

    private final UserRepository userRepository;
    private final ChatRepository chatRepository;
    private final OnlineUserService onlineUserService;
    private final UnreadMessageService unreadMessageService;

    public ContactsController(
            UserRepository userRepository, 
            ChatRepository chatRepository,
            OnlineUserService onlineUserService,
            UnreadMessageService unreadMessageService) {
        this.userRepository = userRepository;
        this.chatRepository = chatRepository;
        this.onlineUserService = onlineUserService;
        this.unreadMessageService = unreadMessageService;
    }

    @GetMapping("/contacts")
    public ResponseEntity<List<ContactDto>> getContacts(Principal principal) {
        String currentUsername = principal.getName();
        
        List<ContactDto> contacts = userRepository.findAll().stream()
                .filter(user -> !user.getUsername().equals(currentUsername))
                .map(user -> {
                    // Get last message with this user
                    ChatMessage lastMessage = chatRepository.findAll().stream()
                            .filter(msg -> 
                                (msg.getSender().equals(currentUsername) && msg.getReceiver().equals(user.getUsername())) ||
                                (msg.getSender().equals(user.getUsername()) && msg.getReceiver().equals(currentUsername))
                            )
                            .max((m1, m2) -> m1.getTimestamp().compareTo(m2.getTimestamp()))
                            .orElse(null);
                    
                    // Count total messages with this user
                    long messageCount = chatRepository.findAll().stream()
                            .filter(msg -> 
                                (msg.getSender().equals(currentUsername) && msg.getReceiver().equals(user.getUsername())) ||
                                (msg.getSender().equals(user.getUsername()) && msg.getReceiver().equals(currentUsername))
                            )
                            .count();
                    
                    // Check if user is online
                    boolean isOnline = onlineUserService.isUserOnline(user.getUsername());
                    
                    // Count unread messages (messages sent TO current user FROM this contact after last read)
                    Instant lastRead = unreadMessageService.getLastReadTimestamp(currentUsername, user.getUsername());
                    long unreadCount = chatRepository.findAll().stream()
                            .filter(msg -> 
                                msg.getSender().equals(user.getUsername()) && 
                                msg.getReceiver().equals(currentUsername) &&
                                msg.getTimestamp().isAfter(lastRead)
                            )
                            .count();
                    
                    return new ContactDto(
                            user.getUsername(),
                            lastMessage != null ? lastMessage.getContent() : null,
                            lastMessage != null ? lastMessage.getTimestamp() : null,
                            lastMessage != null && lastMessage.getSender().equals(currentUsername),
                            messageCount,
                            isOnline,
                            unreadCount
                    );
                })
                .sorted((c1, c2) -> {
                    // Sort by last message timestamp (most recent first)
                    if (c1.lastMessageTime() == null && c2.lastMessageTime() == null) {
                        return c1.username().compareTo(c2.username());
                    }
                    if (c1.lastMessageTime() == null) return 1;
                    if (c2.lastMessageTime() == null) return -1;
                    return c2.lastMessageTime().compareTo(c1.lastMessageTime());
                })
                .collect(Collectors.toList());
        
        return ResponseEntity.ok(contacts);
    }

    @GetMapping("/messages")
    public ResponseEntity<List<ChatMessage>> getMessages(
            @RequestParam String otherUser,
            Principal principal) {
        String currentUsername = principal.getName();
        
        // Mark conversation as read when user opens it
        unreadMessageService.markConversationAsRead(currentUsername, otherUser);
        
        List<ChatMessage> messages = chatRepository.findAll().stream()
                .filter(msg -> 
                    (msg.getSender().equals(currentUsername) && msg.getReceiver().equals(otherUser)) ||
                    (msg.getSender().equals(otherUser) && msg.getReceiver().equals(currentUsername))
                )
                .sorted((m1, m2) -> m1.getTimestamp().compareTo(m2.getTimestamp()))
                .collect(Collectors.toList());
        
        return ResponseEntity.ok(messages);
    }

    @PostMapping("/mark-read")
    public ResponseEntity<Void> markAsRead(
            @RequestParam String otherUser,
            Principal principal) {
        String currentUsername = principal.getName();
        unreadMessageService.markConversationAsRead(currentUsername, otherUser);
        return ResponseEntity.ok().build();
    }

    public record ContactDto(
            String username,
            String lastMessage,
            java.time.Instant lastMessageTime,
            boolean lastMessageIsFromMe,
            long messageCount,
            boolean isOnline,
            long unreadCount
    ) {}
}

