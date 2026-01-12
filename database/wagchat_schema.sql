-- =============================================
-- WAG Chat Application Database Schema
-- =============================================
-- Database: wagchat
-- Description: Complete schema for the WAG messaging application
-- Generated: January 12, 2026
-- =============================================

-- Create database (uncomment if needed)
-- CREATE DATABASE IF NOT EXISTS wagchat CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
-- USE wagchat;

-- =============================================
-- Table: users
-- Description: Stores user account information
-- =============================================
CREATE TABLE IF NOT EXISTS users (
    id CHAR(36) PRIMARY KEY DEFAULT (UUID()),
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,

    INDEX idx_username (username),
    INDEX idx_created_at (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- =============================================
-- Table: chat_message
-- Description: Stores chat messages with media and encryption support
-- =============================================
CREATE TABLE IF NOT EXISTS chat_message (
    id CHAR(36) PRIMARY KEY DEFAULT (UUID()),
    sender VARCHAR(50) NOT NULL,
    receiver VARCHAR(50) NOT NULL,
    content TEXT,
    timestamp TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    deleted BOOLEAN DEFAULT FALSE,
    edited BOOLEAN DEFAULT FALSE,
    edited_at TIMESTAMP NULL,
    reply_to CHAR(36) NULL,
    forwarded_from VARCHAR(50) NULL,

    -- Media sharing fields
    message_type VARCHAR(20) DEFAULT 'text' COMMENT 'text, image, video, file, voice, sticker, gif',
    media_url VARCHAR(500) NULL,
    file_name VARCHAR(255) NULL,
    file_size BIGINT NULL,
    mime_type VARCHAR(100) NULL,

    -- Secret chat fields
    is_secret BOOLEAN DEFAULT FALSE,
    encrypted BOOLEAN DEFAULT FALSE,
    self_destruct_seconds BIGINT NULL,
    expires_at TIMESTAMP NULL,

    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,

    INDEX idx_sender (sender),
    INDEX idx_receiver (receiver),
    INDEX idx_timestamp (timestamp),
    INDEX idx_sender_receiver (sender, receiver),
    INDEX idx_receiver_sender (receiver, sender),
    INDEX idx_deleted (deleted),
    INDEX idx_is_secret (is_secret),
    INDEX idx_expires_at (expires_at),
    INDEX idx_reply_to (reply_to),
    INDEX idx_message_type (message_type),

    FOREIGN KEY (reply_to) REFERENCES chat_message(id) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- =============================================
-- Sample Data Inserts
-- =============================================

-- Sample users
INSERT INTO users (id, username, password) VALUES
('550e8400-e29b-41d4-a716-446655440000', 'alice', '$2a$10$example.hash.for.alice'),
('550e8400-e29b-41d4-a716-446655440001', 'bob', '$2a$10$example.hash.for.bob'),
('550e8400-e29b-41d4-a716-446655440002', 'charlie', '$2a$10$example.hash.for.charlie'),
('550e8400-e29b-41d4-a716-446655440003', 'diana', '$2a$10$example.hash.for.diana'),
('550e8400-e29b-41d4-a716-446655440004', 'eve', '$2a$10$example.hash.for.eve')
ON DUPLICATE KEY UPDATE username = VALUES(username);

-- Sample chat messages (basic text messages)
INSERT INTO chat_message (id, sender, receiver, content, timestamp) VALUES
('660e8400-e29b-41d4-a716-446655440000', 'alice', 'bob', 'Hey Bob! How are you doing?', '2024-01-10 09:00:00'),
('660e8400-e29b-41d4-a716-446655440001', 'bob', 'alice', 'Hi Alice! I''m doing great, thanks! How about you?', '2024-01-10 09:05:00'),
('660e8400-e29b-41d4-a716-446655440002', 'alice', 'bob', 'I''m good too! Working on some exciting projects.', '2024-01-10 09:10:00'),
('660e8400-e29b-41d4-a716-446655440003', 'charlie', 'diana', 'Good morning! Did you see the latest updates?', '2024-01-10 08:30:00'),
('660e8400-e29b-41d4-a716-446655440004', 'diana', 'charlie', 'Morning! Yes, they look promising!', '2024-01-10 08:35:00')
ON DUPLICATE KEY UPDATE content = VALUES(content);

-- Sample media messages
INSERT INTO chat_message (id, sender, receiver, content, message_type, media_url, file_name, file_size, mime_type, timestamp) VALUES
('770e8400-e29b-41d4-a716-446655440000', 'alice', 'bob', 'Check out this cool image!', 'image', '/uploads/268c2aed-ef71-4126-a563-ce012747adbc.jpg', 'cool_image.jpg', 2048576, 'image/jpeg', '2024-01-10 09:15:00'),
('770e8400-e29b-41d4-a716-446655440001', 'bob', 'alice', 'Here''s a video I recorded', 'video', '/uploads/0833f6f8-ff61-4428-ad2c-d59c93090095.webm', 'demo_video.webm', 15728640, 'video/webm', '2024-01-10 09:20:00'),
('770e8400-e29b-41d4-a716-446655440002', 'charlie', 'diana', 'Important document attached', 'file', '/uploads/7008b7c3-5c66-44d5-8a07-27fd59c888c1.pdf', 'report_q4.pdf', 5242880, 'application/pdf', '2024-01-10 08:40:00')
ON DUPLICATE KEY UPDATE content = VALUES(content);

-- Sample edited and replied messages
INSERT INTO chat_message (id, sender, receiver, content, edited, edited_at, timestamp) VALUES
('880e8400-e29b-41d4-a716-446655440000', 'eve', 'alice', 'I think we should meet at 3 PM instead of 2 PM', TRUE, '2024-01-10 10:30:00', '2024-01-10 10:00:00')
ON DUPLICATE KEY UPDATE content = VALUES(content);

INSERT INTO chat_message (id, sender, receiver, content, reply_to, timestamp) VALUES
('880e8400-e29b-41d4-a716-446655440001', 'alice', 'eve', 'Sounds good! See you then.', '880e8400-e29b-41d4-a716-446655440000', '2024-01-10 10:35:00')
ON DUPLICATE KEY UPDATE content = VALUES(content);

-- Sample forwarded message
INSERT INTO chat_message (id, sender, receiver, content, forwarded_from, timestamp) VALUES
('990e8400-e29b-41d4-a716-446655440000', 'bob', 'charlie', 'Hey Bob! How are you doing?', 'alice', '2024-01-10 11:00:00')
ON DUPLICATE KEY UPDATE content = VALUES(content);

-- Sample secret message (self-destructing)
INSERT INTO chat_message (id, sender, receiver, content, is_secret, self_destruct_seconds, expires_at, timestamp) VALUES
('aa0e8400-e29b-41d4-a716-446655440000', 'alice', 'bob', 'This is a secret message that will self-destruct in 1 hour', TRUE, 3600, DATE_ADD('2024-01-10 12:00:00', INTERVAL 1 HOUR), '2024-01-10 12:00:00')
ON DUPLICATE KEY UPDATE content = VALUES(content);

-- =============================================
-- Common Queries Used by the Application
-- =============================================

-- 1. Find user by username (used for authentication)
-- SELECT * FROM users WHERE username = ?;

-- 2. Get all messages between two users (conversation history)
-- SELECT * FROM chat_message
-- WHERE (sender = ? AND receiver = ?) OR (sender = ? AND receiver = ?)
-- AND deleted = FALSE
-- ORDER BY timestamp ASC;

-- 3. Get recent messages for a user (inbox/last messages)
-- SELECT cm.*,
--        CASE WHEN cm.sender = ? THEN cm.receiver ELSE cm.sender END as other_user
-- FROM chat_message cm
-- WHERE (cm.sender = ? OR cm.receiver = ?)
-- AND cm.deleted = FALSE
-- AND cm.timestamp = (
--     SELECT MAX(timestamp)
--     FROM chat_message
--     WHERE (sender = cm.sender AND receiver = cm.receiver)
--        OR (sender = cm.receiver AND receiver = cm.sender)
-- )
-- ORDER BY cm.timestamp DESC;

-- 4. Get messages by type (for media gallery)
-- SELECT * FROM chat_message
-- WHERE (sender = ? OR receiver = ?)
-- AND message_type IN ('image', 'video', 'file')
-- AND deleted = FALSE
-- ORDER BY timestamp DESC;

-- 5. Get messages that need to be self-destructed
-- SELECT * FROM chat_message
-- WHERE is_secret = TRUE
-- AND expires_at IS NOT NULL
-- AND expires_at <= NOW()
-- AND deleted = FALSE;

-- 6. Search messages by content (for message search)
-- SELECT * FROM chat_message
-- WHERE (sender = ? OR receiver = ?)
-- AND content LIKE CONCAT('%', ?, '%')
-- AND deleted = FALSE
-- ORDER BY timestamp DESC;

-- 7. Get message thread (replies to a specific message)
-- SELECT * FROM chat_message
-- WHERE reply_to = ?
-- AND deleted = FALSE
-- ORDER BY timestamp ASC;

-- 8. Get user's contact list (users they've chatted with)
-- SELECT DISTINCT
--     CASE WHEN sender = ? THEN receiver ELSE sender END as contact_username,
--     MAX(timestamp) as last_message_time,
--     COUNT(*) as message_count
-- FROM chat_message
-- WHERE (sender = ? OR receiver = ?)
-- AND deleted = FALSE
-- GROUP BY contact_username
-- ORDER BY last_message_time DESC;

-- 9. Soft delete a message
-- UPDATE chat_message SET deleted = TRUE, updated_at = NOW() WHERE id = ?;

-- 10. Mark message as edited
-- UPDATE chat_message SET edited = TRUE, edited_at = NOW(), content = ?, updated_at = NOW() WHERE id = ?;

-- 11. Get message statistics for a user
-- SELECT
--     COUNT(*) as total_messages,
--     COUNT(CASE WHEN message_type = 'text' THEN 1 END) as text_messages,
--     COUNT(CASE WHEN message_type IN ('image', 'video') THEN 1 END) as media_messages,
--     COUNT(CASE WHEN message_type = 'file' THEN 1 END) as file_messages,
--     COUNT(CASE WHEN is_secret = TRUE THEN 1 END) as secret_messages
-- FROM chat_message
-- WHERE sender = ?
-- AND deleted = FALSE;

-- 12. Clean up expired secret messages (to be run periodically)
-- UPDATE chat_message
-- SET content = '[Message deleted - self-destructed]',
--     deleted = TRUE,
--     updated_at = NOW()
-- WHERE is_secret = TRUE
-- AND expires_at <= NOW()
-- AND deleted = FALSE;

-- =============================================
-- Useful Views (Optional)
-- =============================================

-- View for active conversations
CREATE OR REPLACE VIEW active_conversations AS
SELECT
    LEAST(sender, receiver) as user1,
    GREATEST(sender, receiver) as user2,
    COUNT(*) as message_count,
    MAX(timestamp) as last_message_time,
    SUM(CASE WHEN deleted = FALSE THEN 1 ELSE 0 END) as active_messages
FROM chat_message
GROUP BY LEAST(sender, receiver), GREATEST(sender, receiver)
HAVING active_messages > 0
ORDER BY last_message_time DESC;

-- View for media files
CREATE OR REPLACE VIEW media_files AS
SELECT
    id,
    sender,
    receiver,
    message_type,
    media_url,
    file_name,
    file_size,
    mime_type,
    timestamp
FROM chat_message
WHERE message_type IN ('image', 'video', 'file', 'voice')
AND media_url IS NOT NULL
AND deleted = FALSE
ORDER BY timestamp DESC;

-- =============================================
-- Indexes for Performance (Additional)
-- =============================================

-- Composite index for conversation queries
CREATE INDEX idx_conversation_timestamp ON chat_message (sender, receiver, timestamp);
CREATE INDEX idx_conversation_reverse ON chat_message (receiver, sender, timestamp);

-- Index for message search
CREATE FULLTEXT INDEX idx_message_content ON chat_message (content);

-- Index for expired messages cleanup
CREATE INDEX idx_expires_at_active ON chat_message (expires_at, deleted, is_secret);

-- =============================================
-- Constraints and Triggers (Optional)
-- =============================================

-- Trigger to automatically set expires_at when self_destruct_seconds is set
DELIMITER //
CREATE TRIGGER IF NOT EXISTS set_expires_at
    BEFORE INSERT ON chat_message
    FOR EACH ROW
BEGIN
    IF NEW.self_destruct_seconds IS NOT NULL AND NEW.self_destruct_seconds > 0 THEN
        SET NEW.expires_at = DATE_ADD(NOW(), INTERVAL NEW.self_destruct_seconds SECOND);
    END IF;
END;//
DELIMITER ;

-- Trigger to update expires_at when self_destruct_seconds is updated
DELIMITER //
CREATE TRIGGER IF NOT EXISTS update_expires_at
    BEFORE UPDATE ON chat_message
    FOR EACH ROW
BEGIN
    IF NEW.self_destruct_seconds IS NOT NULL
       AND NEW.self_destruct_seconds > 0
       AND (OLD.self_destruct_seconds IS NULL OR OLD.self_destruct_seconds != NEW.self_destruct_seconds) THEN
        SET NEW.expires_at = DATE_ADD(NOW(), INTERVAL NEW.self_destruct_seconds SECOND);
    END IF;
END;//
DELIMITER ;

-- =============================================
-- End of Schema File
-- =============================================
