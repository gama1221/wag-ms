package com.pulse.wag.service;

import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class OnlineUserService {

    private final Set<String> onlineUsers = ConcurrentHashMap.newKeySet();
    // Map session ID to username for tracking disconnections
    private final Map<String, String> sessionToUser = new ConcurrentHashMap<>();
    // Map username to session count (user can have multiple sessions)
    private final Map<String, Integer> userSessionCount = new ConcurrentHashMap<>();

    public void userConnected(String username, String sessionId) {
        if (username == null || username.isBlank()) {
            return;
        }
        
        onlineUsers.add(username);
        
        if (sessionId != null) {
            sessionToUser.put(sessionId, username);
            // Increment session count for this user
            userSessionCount.compute(username, (k, v) -> (v == null) ? 1 : v + 1);
        }
    }

    public void userDisconnected(String username) {
        if (username == null || username.isBlank()) {
            return;
        }
        
        // Decrement session count
        userSessionCount.computeIfPresent(username, (k, v) -> {
            int newCount = v - 1;
            if (newCount <= 0) {
                onlineUsers.remove(username);
                return null; // Remove from map
            }
            return newCount;
        });
        
        // If no more sessions, remove from online users
        if (userSessionCount.getOrDefault(username, 0) <= 0) {
            onlineUsers.remove(username);
        }
    }

    public void userDisconnectedBySession(String sessionId) {
        if (sessionId == null) {
            return;
        }
        
        String username = sessionToUser.remove(sessionId);
        if (username != null) {
            userDisconnected(username);
        }
    }

    public boolean isUserOnline(String username) {
        if (username == null || username.isBlank()) {
            return false;
        }
        return onlineUsers.contains(username);
    }

    public Set<String> getOnlineUsers() {
        return Set.copyOf(onlineUsers);
    }
}

