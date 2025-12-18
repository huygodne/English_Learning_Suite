-- ============================================================
-- FILE 1: CẤU TRÚC DATABASE (STRUCTURE)
-- Tạo database, bảng, cột, ràng buộc, indexes
-- Dựa trên code thực tế từ các Entity Java
-- ============================================================

-- Xóa database cũ nếu tồn tại
DROP DATABASE IF EXISTS `englishwebsite`;

-- Tạo database mới
CREATE DATABASE `englishwebsite` 
CHARACTER SET utf8mb4 
COLLATE utf8mb4_unicode_ci;

USE `englishwebsite`;

-- ============================================================
-- BẢNG 1: ACCOUNTS (Người dùng)
-- ============================================================
CREATE TABLE `accounts` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `username` VARCHAR(255) NOT NULL UNIQUE,
  `password` VARCHAR(255) NOT NULL,
  `full_name` VARCHAR(255) DEFAULT NULL,
  `phone_number` VARCHAR(255) DEFAULT NULL,
  `role` VARCHAR(50) NOT NULL DEFAULT 'USER',
  `elo_rating` INT DEFAULT 1500,
  `grammar_proficiency` DOUBLE DEFAULT 0.0,
  `vocab_proficiency` DOUBLE DEFAULT 0.0,
  `listening_proficiency` DOUBLE DEFAULT 0.0,
  `created_at` DATETIME DEFAULT NULL,
  PRIMARY KEY (`id`),
  INDEX `idx_username` (`username`),
  INDEX `idx_role` (`role`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================
-- BẢNG 2: LESSONS (Bài học)
-- ============================================================
CREATE TABLE `lessons` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `lesson_number` INT NOT NULL,
  `level` INT NOT NULL,
  `name` VARCHAR(500) NOT NULL,
  `audio_url` VARCHAR(500) DEFAULT NULL,
  `is_active` BOOLEAN DEFAULT TRUE,
  `difficulty_rating` INT DEFAULT 1500,
  `grammar_weight` DOUBLE DEFAULT 0.33,
  `vocab_weight` DOUBLE DEFAULT 0.33,
  `listening_weight` DOUBLE DEFAULT 0.34,
  PRIMARY KEY (`id`),
  INDEX `idx_level` (`level`),
  INDEX `idx_lesson_number` (`lesson_number`),
  INDEX `idx_difficulty_rating` (`difficulty_rating`),
  INDEX `idx_is_active` (`is_active`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================
-- BẢNG 3: VOCABULARIES (Từ vựng)
-- ============================================================
CREATE TABLE `vocabularies` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `lesson_id` BIGINT NOT NULL,
  `word_english` VARCHAR(255) NOT NULL,
  `phonetic_spelling` VARCHAR(255) DEFAULT NULL,
  `vietnamese_meaning` VARCHAR(500) DEFAULT NULL,
  `image_url` VARCHAR(500) DEFAULT NULL,
  `audio_url` VARCHAR(500) DEFAULT NULL,
  `example_sentence_english` TEXT DEFAULT NULL,
  `example_sentence_vietnamese` TEXT DEFAULT NULL,
  PRIMARY KEY (`id`),
  FOREIGN KEY (`lesson_id`) REFERENCES `lessons` (`id`) ON DELETE CASCADE,
  INDEX `idx_lesson_id` (`lesson_id`),
  INDEX `idx_word_english` (`word_english`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================
-- BẢNG 4: GRAMMARS (Ngữ pháp)
-- ============================================================
CREATE TABLE `grammars` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `lesson_id` BIGINT NOT NULL,
  `explanation_english` TEXT DEFAULT NULL,
  `explanation_vietnamese` TEXT DEFAULT NULL,
  PRIMARY KEY (`id`),
  FOREIGN KEY (`lesson_id`) REFERENCES `lessons` (`id`) ON DELETE CASCADE,
  INDEX `idx_lesson_id` (`lesson_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================
-- BẢNG 5: CONVERSATIONS (Hội thoại)
-- ============================================================
CREATE TABLE `conversations` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `lesson_id` BIGINT NOT NULL,
  `title` VARCHAR(500) DEFAULT NULL,
  `audio_url` VARCHAR(500) DEFAULT NULL,
  PRIMARY KEY (`id`),
  FOREIGN KEY (`lesson_id`) REFERENCES `lessons` (`id`) ON DELETE CASCADE,
  INDEX `idx_lesson_id` (`lesson_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================
-- BẢNG 6: SENTENCES (Câu trong hội thoại)
-- ============================================================
CREATE TABLE `sentences` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `conversation_id` BIGINT NOT NULL,
  `character_name` VARCHAR(255) DEFAULT NULL,
  `text_english` TEXT DEFAULT NULL,
  `text_vietnamese` TEXT DEFAULT NULL,
  PRIMARY KEY (`id`),
  FOREIGN KEY (`conversation_id`) REFERENCES `conversations` (`id`) ON DELETE CASCADE,
  INDEX `idx_conversation_id` (`conversation_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================
-- BẢNG 7: TESTS (Bài kiểm tra)
-- ============================================================
CREATE TABLE `tests` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `name` VARCHAR(500) NOT NULL,
  `level` INT NOT NULL,
  `audio_url` VARCHAR(500) DEFAULT NULL,
  PRIMARY KEY (`id`),
  INDEX `idx_level` (`level`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================
-- BẢNG 8: QUESTIONS (Câu hỏi)
-- ============================================================
CREATE TABLE `questions` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `test_id` BIGINT DEFAULT NULL,
  `lesson_id` BIGINT DEFAULT NULL,
  `question_text` TEXT NOT NULL,
  `question_type` VARCHAR(100) NOT NULL,
  `image_url` VARCHAR(500) DEFAULT NULL,
  `explanation` TEXT DEFAULT NULL,
  PRIMARY KEY (`id`),
  FOREIGN KEY (`test_id`) REFERENCES `tests` (`id`) ON DELETE CASCADE,
  FOREIGN KEY (`lesson_id`) REFERENCES `lessons` (`id`) ON DELETE CASCADE,
  INDEX `idx_test_id` (`test_id`),
  INDEX `idx_lesson_id` (`lesson_id`),
  INDEX `idx_question_type` (`question_type`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================
-- BẢNG 9: ANSWER_OPTIONS (Đáp án)
-- ============================================================
CREATE TABLE `answer_options` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `question_id` BIGINT NOT NULL,
  `option_text` TEXT NOT NULL,
  `is_correct` BOOLEAN NOT NULL DEFAULT FALSE,
  PRIMARY KEY (`id`),
  FOREIGN KEY (`question_id`) REFERENCES `questions` (`id`) ON DELETE CASCADE,
  INDEX `idx_question_id` (`question_id`),
  INDEX `idx_is_correct` (`is_correct`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================
-- BẢNG 10: LESSON_PROGRESS (Tiến độ bài học)
-- ============================================================
CREATE TABLE `lesson_progress` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `account_id` BIGINT NOT NULL,
  `lesson_id` BIGINT NOT NULL,
  `score` INT DEFAULT 0,
  `is_completed` BOOLEAN DEFAULT FALSE,
  `time_spent_seconds` INT DEFAULT NULL,
  `completed_at` DATETIME DEFAULT NULL,
  PRIMARY KEY (`id`),
  FOREIGN KEY (`account_id`) REFERENCES `accounts` (`id`) ON DELETE CASCADE,
  FOREIGN KEY (`lesson_id`) REFERENCES `lessons` (`id`) ON DELETE CASCADE,
  UNIQUE KEY `unique_account_lesson` (`account_id`, `lesson_id`),
  INDEX `idx_account_id` (`account_id`),
  INDEX `idx_lesson_id` (`lesson_id`),
  INDEX `idx_is_completed` (`is_completed`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================
-- BẢNG 11: TEST_PROGRESS (Tiến độ bài kiểm tra)
-- ============================================================
CREATE TABLE `test_progress` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `account_id` BIGINT NOT NULL,
  `test_id` BIGINT NOT NULL,
  `score` INT DEFAULT 0,
  `time_spent_seconds` INT DEFAULT NULL,
  `completed_at` DATETIME DEFAULT NULL,
  PRIMARY KEY (`id`),
  FOREIGN KEY (`account_id`) REFERENCES `accounts` (`id`) ON DELETE CASCADE,
  FOREIGN KEY (`test_id`) REFERENCES `tests` (`id`) ON DELETE CASCADE,
  INDEX `idx_account_id` (`account_id`),
  INDEX `idx_test_id` (`test_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================
-- BẢNG 12: VOCABULARY_PROGRESS (Tiến độ từ vựng)
-- ============================================================
CREATE TABLE `vocabulary_progress` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `account_id` BIGINT NOT NULL,
  `vocabulary_id` BIGINT NOT NULL,
  `remembered` BOOLEAN DEFAULT FALSE,
  `mastery_level` INT DEFAULT 0,
  `review_count` INT DEFAULT 0,
  `last_reviewed_at` DATETIME DEFAULT NULL,
  PRIMARY KEY (`id`),
  FOREIGN KEY (`account_id`) REFERENCES `accounts` (`id`) ON DELETE CASCADE,
  FOREIGN KEY (`vocabulary_id`) REFERENCES `vocabularies` (`id`) ON DELETE CASCADE,
  UNIQUE KEY `unique_account_vocabulary` (`account_id`, `vocabulary_id`),
  INDEX `idx_account_id` (`account_id`),
  INDEX `idx_vocabulary_id` (`vocabulary_id`),
  INDEX `idx_remembered` (`remembered`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================
-- BẢNG 13: CHAT_MESSAGE (Tin nhắn chatbot)
-- ============================================================
CREATE TABLE `chat_message` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `account_id` BIGINT NOT NULL,
  `message_content` TEXT NOT NULL,
  `sender` VARCHAR(50) NOT NULL,
  `timestamp` DATETIME NOT NULL,
  PRIMARY KEY (`id`),
  FOREIGN KEY (`account_id`) REFERENCES `accounts` (`id`) ON DELETE CASCADE,
  INDEX `idx_account_id` (`account_id`),
  INDEX `idx_timestamp` (`timestamp`),
  INDEX `idx_sender` (`sender`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================
-- BẢNG 14: MEDIA_ASSETS (Kho media)
-- ============================================================
CREATE TABLE `media_assets` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `original_filename` VARCHAR(500) DEFAULT NULL,
  `stored_filename` VARCHAR(500) DEFAULT NULL,
  `content_type` VARCHAR(255) DEFAULT NULL,
  `type` VARCHAR(50) DEFAULT NULL,
  `category` VARCHAR(255) DEFAULT NULL,
  `description` TEXT DEFAULT NULL,
  `public_url` VARCHAR(500) DEFAULT NULL,
  `created_at` DATETIME DEFAULT NULL,
  PRIMARY KEY (`id`),
  INDEX `idx_type` (`type`),
  INDEX `idx_category` (`category`),
  INDEX `idx_created_at` (`created_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================
-- BẢNG 15: PRONUNCIATION_SAMPLES (Mẫu phát âm)
-- ============================================================
CREATE TABLE `pronunciation_samples` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `category` VARCHAR(255) DEFAULT NULL,
  `term` VARCHAR(255) DEFAULT NULL,
  `ipa` VARCHAR(255) DEFAULT NULL,
  `description` TEXT DEFAULT NULL,
  `image_url` VARCHAR(500) DEFAULT NULL,
  `audio_url` VARCHAR(500) DEFAULT NULL,
  PRIMARY KEY (`id`),
  INDEX `idx_category` (`category`),
  INDEX `idx_term` (`term`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================
-- HOÀN TẤT TẠO CẤU TRÚC
-- ============================================================
SELECT 'Database structure created successfully!' AS Status;
