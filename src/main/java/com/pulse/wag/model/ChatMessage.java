package com.pulse.wag.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;

import java.time.Instant;
import java.util.UUID;

@Entity
public class ChatMessage {

    @Id
    @GeneratedValue
    private UUID id;

    private String sender;
    private String receiver;
    private String content;
    private Instant timestamp;
    private boolean deleted = false;
    private boolean edited = false;
    private Instant editedAt;
    private UUID replyTo; // Reference to original message being replied to
    private String forwardedFrom; // Username of original sender if forwarded
    
    // Media sharing fields
    private String messageType = "text"; // text, image, video, file, voice, sticker, gif
    private String mediaUrl; // URL to the media file
    private String fileName; // Original filename for files
    private Long fileSize; // File size in bytes
    private String mimeType; // MIME type of the media
    
    // Secret chat fields
    private boolean isSecret = false; // Whether this is a secret chat message
    private boolean encrypted = false; // Whether content is encrypted
    private Long selfDestructSeconds; // Seconds until message self-destructs (null = no self-destruct)
    private Instant expiresAt; // When the message expires (for self-destruct)

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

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

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public Instant getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(Instant timestamp) {
        this.timestamp = timestamp;
    }

    public boolean isDeleted() {
        return deleted;
    }

    public void setDeleted(boolean deleted) {
        this.deleted = deleted;
    }

    public boolean isEdited() {
        return edited;
    }

    public void setEdited(boolean edited) {
        this.edited = edited;
    }

    public Instant getEditedAt() {
        return editedAt;
    }

    public void setEditedAt(Instant editedAt) {
        this.editedAt = editedAt;
    }

    public UUID getReplyTo() {
        return replyTo;
    }

    public void setReplyTo(UUID replyTo) {
        this.replyTo = replyTo;
    }

    public String getForwardedFrom() {
        return forwardedFrom;
    }

    public void setForwardedFrom(String forwardedFrom) {
        this.forwardedFrom = forwardedFrom;
    }

    public String getMessageType() {
        return messageType;
    }

    public void setMessageType(String messageType) {
        this.messageType = messageType;
    }

    public String getMediaUrl() {
        return mediaUrl;
    }

    public void setMediaUrl(String mediaUrl) {
        this.mediaUrl = mediaUrl;
    }

    public String getFileName() {
        return fileName;
    }

    public void setFileName(String fileName) {
        this.fileName = fileName;
    }

    public Long getFileSize() {
        return fileSize;
    }

    public void setFileSize(Long fileSize) {
        this.fileSize = fileSize;
    }

    public String getMimeType() {
        return mimeType;
    }

    public void setMimeType(String mimeType) {
        this.mimeType = mimeType;
    }

    public boolean isSecret() {
        return isSecret;
    }

    public void setSecret(boolean secret) {
        isSecret = secret;
    }

    public boolean isEncrypted() {
        return encrypted;
    }

    public void setEncrypted(boolean encrypted) {
        this.encrypted = encrypted;
    }

    public Long getSelfDestructSeconds() {
        return selfDestructSeconds;
    }

    public void setSelfDestructSeconds(Long selfDestructSeconds) {
        this.selfDestructSeconds = selfDestructSeconds;
        // Calculate expiresAt when selfDestructSeconds is set
        if (selfDestructSeconds != null && selfDestructSeconds > 0) {
            this.expiresAt = Instant.now().plusSeconds(selfDestructSeconds);
        }
    }

    public Instant getExpiresAt() {
        return expiresAt;
    }

    public void setExpiresAt(Instant expiresAt) {
        this.expiresAt = expiresAt;
    }
}
