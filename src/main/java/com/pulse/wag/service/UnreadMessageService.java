package com.pulse.wag.service;

import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class UnreadMessageService {

    // Map: "username1:username2" -> last read timestamp
    // Key format: smaller username:larger username (normalized)
    private final Map<String, Instant> lastReadTimestamps = new ConcurrentHashMap<>();

    public void markConversationAsRead(String currentUser, String otherUser) {
        String key = normalizeKey(currentUser, otherUser);
        lastReadTimestamps.put(key, Instant.now());
    }

    public Instant getLastReadTimestamp(String currentUser, String otherUser) {
        String key = normalizeKey(currentUser, otherUser);
        return lastReadTimestamps.getOrDefault(key, Instant.EPOCH);
    }

    public long getUnreadCount(String currentUser, String otherUser, Instant lastMessageTime) {
        if (lastMessageTime == null) {
            return 0;
        }
        
        Instant lastRead = getLastReadTimestamp(currentUser, otherUser);
        // If last message is after last read, there might be unread messages
        // We'll count in the controller by checking message timestamps
        return 0; // Placeholder, actual count done in controller
    }

    private String normalizeKey(String user1, String user2) {
        // Always use same order for key regardless of parameter order
        return user1.compareTo(user2) < 0 ? user1 + ":" + user2 : user2 + ":" + user1;
    }
}

