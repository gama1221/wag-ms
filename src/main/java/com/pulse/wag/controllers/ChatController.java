package com.pulse.wag.controllers;

import com.pulse.wag.model.ChatMessage;
import com.pulse.wag.repository.ChatRepository;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;

import java.security.Principal;
import java.time.Instant;

@Controller
public class ChatController {

    private final SimpMessagingTemplate template;
    private final ChatRepository repository;

    public ChatController(
            SimpMessagingTemplate template,
            ChatRepository repository) {
        this.template = template;
        this.repository = repository;
    }

    @MessageMapping("/chat.private")
    public void send(ChatMessage message, Principal principal) {

        message.setSender(principal.getName());
        message.setTimestamp(Instant.now());

        // If replying to a message, validate the replyTo message exists and is in the same conversation
        if (message.getReplyTo() != null) {
            ChatMessage repliedMessage = repository.findById(message.getReplyTo())
                    .orElse(null);
            if (repliedMessage != null) {
                // Verify the replied message is part of this conversation
                boolean isValidReply = (repliedMessage.getSender().equals(principal.getName()) && 
                                       repliedMessage.getReceiver().equals(message.getReceiver())) ||
                                      (repliedMessage.getReceiver().equals(principal.getName()) && 
                                       repliedMessage.getSender().equals(message.getReceiver()));
                if (!isValidReply) {
                    message.setReplyTo(null); // Invalid reply, remove reference
                }
            } else {
                message.setReplyTo(null); // Message not found, remove reference
            }
        }

        // Save message to get the generated ID
        ChatMessage savedMessage = repository.save(message);

        // Send to receiver
        template.convertAndSendToUser(
                savedMessage.getReceiver(),
                "/queue/messages",
                savedMessage
        );
        
        // Also send to sender for confirmation (with actual ID and timestamp from database)
        template.convertAndSendToUser(
                savedMessage.getSender(),
                "/queue/messages",
                savedMessage
        );
    }

    @MessageMapping("/typing.start")
    public void handleTypingStart(TypingEvent event, Principal principal) {
        event.setSender(principal.getName());
        template.convertAndSendToUser(
                event.getReceiver(),
                "/queue/typing",
                event
        );
    }

    @MessageMapping("/typing.stop")
    public void handleTypingStop(TypingEvent event, Principal principal) {
        event.setSender(principal.getName());
        template.convertAndSendToUser(
                event.getReceiver(),
                "/queue/typing",
                event
        );
    }

    // Voice call signaling
    @MessageMapping("/call.offer")
    public void handleCallOffer(CallSignal signal, Principal principal) {
        signal.setFrom(principal.getName());
        template.convertAndSendToUser(
                signal.getTo(),
                "/queue/call-signal",
                signal
        );
    }

    @MessageMapping("/call.answer")
    public void handleCallAnswer(CallSignal signal, Principal principal) {
        signal.setFrom(principal.getName());
        template.convertAndSendToUser(
                signal.getTo(),
                "/queue/call-signal",
                signal
        );
    }

    @MessageMapping("/call.ice-candidate")
    public void handleIceCandidate(CallSignal signal, Principal principal) {
        signal.setFrom(principal.getName());
        template.convertAndSendToUser(
                signal.getTo(),
                "/queue/call-signal",
                signal
        );
    }

    @MessageMapping("/call.end")
    public void handleCallEnd(CallSignal signal, Principal principal) {
        signal.setFrom(principal.getName());
        template.convertAndSendToUser(
                signal.getTo(),
                "/queue/call-signal",
                signal
        );
    }

    public static class TypingEvent {
        private String sender;
        private String receiver;
        private boolean typing;

        public String getSender() {
            return sender;
        }

        public void setSender(String sender) {
            this.sender = sender;
        }

        public String getReceiver() {
            return receiver;
        }

        public void setReceiver(String receiver) {
            this.receiver = receiver;
        }

        public boolean isTyping() {
            return typing;
        }

        public void setTyping(boolean typing) {
            this.typing = typing;
        }
    }

    public static class CallSignal {
        private String type; // offer, answer, ice-candidate, end
        private String from;
        private String to;
        private String offer; // SDP offer
        private String answer; // SDP answer
        private String iceCandidate; // ICE candidate
        private boolean encrypted; // Whether signaling is encrypted

        public String getType() {
            return type;
        }

        public void setType(String type) {
            this.type = type;
        }

        public String getFrom() {
            return from;
        }

        public void setFrom(String from) {
            this.from = from;
        }

        public String getTo() {
            return to;
        }

        public void setTo(String to) {
            this.to = to;
        }

        public String getOffer() {
            return offer;
        }

        public void setOffer(String offer) {
            this.offer = offer;
        }

        public String getAnswer() {
            return answer;
        }

        public void setAnswer(String answer) {
            this.answer = answer;
        }

        public String getIceCandidate() {
            return iceCandidate;
        }

        public void setIceCandidate(String iceCandidate) {
            this.iceCandidate = iceCandidate;
        }

        public boolean isEncrypted() {
            return encrypted;
        }

        public void setEncrypted(boolean encrypted) {
            this.encrypted = encrypted;
        }
    }
}
