-- ============================================================
-- Migration: Thêm tracking fields cho Lesson
-- Date: 2024
-- Description: Thêm total_attempts và total_correct_answers 
--              để track hiệu suất thực tế của bài học
-- ============================================================

USE `englishwebsite`;

-- Kiểm tra xem cột đã tồn tại chưa (tránh lỗi khi chạy lại)
SET @col_exists = 0;
SELECT COUNT(*) INTO @col_exists
FROM INFORMATION_SCHEMA.COLUMNS
WHERE TABLE_SCHEMA = 'englishwebsite'
  AND TABLE_NAME = 'lessons'
  AND COLUMN_NAME = 'total_attempts';

-- Chỉ thêm nếu chưa tồn tại
SET @sql = IF(@col_exists = 0,
    'ALTER TABLE `lessons` ADD COLUMN `total_attempts` BIGINT DEFAULT 0 NOT NULL AFTER `listening_weight`',
    'SELECT "Column total_attempts already exists" AS message');
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- Kiểm tra và thêm total_correct_answers
SET @col_exists = 0;
SELECT COUNT(*) INTO @col_exists
FROM INFORMATION_SCHEMA.COLUMNS
WHERE TABLE_SCHEMA = 'englishwebsite'
  AND TABLE_NAME = 'lessons'
  AND COLUMN_NAME = 'total_correct_answers';

SET @sql = IF(@col_exists = 0,
    'ALTER TABLE `lessons` ADD COLUMN `total_correct_answers` BIGINT DEFAULT 0 NOT NULL AFTER `total_attempts`',
    'SELECT "Column total_correct_answers already exists" AS message');
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- Thêm index để tối ưu query cho calibration
SET @index_exists = 0;
SELECT COUNT(*) INTO @index_exists
FROM INFORMATION_SCHEMA.STATISTICS
WHERE TABLE_SCHEMA = 'englishwebsite'
  AND TABLE_NAME = 'lessons'
  AND INDEX_NAME = 'idx_total_attempts';

SET @sql = IF(@index_exists = 0,
    'CREATE INDEX `idx_total_attempts` ON `lessons` (`total_attempts`)',
    'SELECT "Index idx_total_attempts already exists" AS message');
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- Validate: Đảm bảo total_correct_answers <= total_attempts
UPDATE `lessons` 
SET `total_correct_answers` = LEAST(`total_correct_answers`, `total_attempts`)
WHERE `total_correct_answers` > `total_attempts`;

-- Đảm bảo giá trị không âm
UPDATE `lessons` 
SET `total_attempts` = 0 
WHERE `total_attempts` < 0;

UPDATE `lessons` 
SET `total_correct_answers` = 0 
WHERE `total_correct_answers` < 0;

SELECT 'Migration completed successfully!' AS result;

