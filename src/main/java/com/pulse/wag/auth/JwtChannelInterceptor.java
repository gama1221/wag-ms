package com.pulse.wag.auth;

import com.pulse.wag.service.OnlineUserService;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.simp.stomp.StompCommand;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.messaging.support.ChannelInterceptor;
import org.springframework.messaging.support.MessageHeaderAccessor;
import org.springframework.stereotype.Component;

@Component
public class JwtChannelInterceptor implements ChannelInterceptor {

    private final JwtUtil jwtUtil;
    private final OnlineUserService onlineUserService;

    public JwtChannelInterceptor(JwtUtil jwtUtil, OnlineUserService onlineUserService) {
        this.jwtUtil = jwtUtil;
        this.onlineUserService = onlineUserService;
    }

    @Override
    public Message<?> preSend(Message<?> message, MessageChannel channel) {

        var accessor = MessageHeaderAccessor
                .getAccessor(message, StompHeaderAccessor.class);

        if (accessor != null) {
            String sessionId = accessor.getSessionId();
            
            if (StompCommand.CONNECT.equals(accessor.getCommand())) {
                // Try to resolve username from JWT token if present
                var header = accessor.getFirstNativeHeader("Authorization");
                String resolvedUsername = null;

                if (header != null && !header.isBlank()) {
                    var token = header.replace("Bearer ", "");
                    resolvedUsername = jwtUtil.extractUsername(token);
                } else {
                    // Fallback: allow plain username header for simpler clients
                    resolvedUsername = accessor.getFirstNativeHeader("username");
                }

                final String username = resolvedUsername;
                if (username != null && !username.isBlank()) {
                    accessor.setUser(() -> username);
                    // Mark user as online with session ID
                    onlineUserService.userConnected(username, sessionId);
                }
            } else if (StompCommand.DISCONNECT.equals(accessor.getCommand())) {
                // Try to get username from Principal first
                var user = accessor.getUser();
                if (user != null) {
                    onlineUserService.userDisconnected(user.getName());
                } else if (sessionId != null) {
                    // Fallback: use session ID to find username
                    onlineUserService.userDisconnectedBySession(sessionId);
                }
            }
        }
        return message;
    }

    @Override
    public void afterSendCompletion(Message<?> message, MessageChannel channel, boolean sent, Exception ex) {
        // Also handle disconnect in afterSendCompletion as a fallback
        var accessor = MessageHeaderAccessor
                .getAccessor(message, StompHeaderAccessor.class);

        if (accessor != null && StompCommand.DISCONNECT.equals(accessor.getCommand())) {
            var user = accessor.getUser();
            String sessionId = accessor.getSessionId();
            
            if (user != null) {
                onlineUserService.userDisconnected(user.getName());
            } else if (sessionId != null) {
                onlineUserService.userDisconnectedBySession(sessionId);
            }
        }
    }
}
