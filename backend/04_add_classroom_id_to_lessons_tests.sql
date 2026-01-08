USE `englishwebsite`;

SET @col_exists = (
    SELECT COUNT(*) 
    FROM INFORMATION_SCHEMA.COLUMNS 
    WHERE TABLE_SCHEMA = 'englishwebsite' 
    AND TABLE_NAME = 'lessons' 
    AND COLUMN_NAME = 'classroom_id'
);

SET @sql = IF(@col_exists = 0,
    'ALTER TABLE `lessons` ADD COLUMN `classroom_id` BIGINT DEFAULT NULL AFTER `teacher_id`',
    'SELECT "✓ Column classroom_id already exists in lessons table" AS Status'
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @idx_exists = (
    SELECT COUNT(*) 
    FROM INFORMATION_SCHEMA.STATISTICS 
    WHERE TABLE_SCHEMA = 'englishwebsite' 
    AND TABLE_NAME = 'lessons' 
    AND INDEX_NAME = 'idx_lessons_classroom_id'
);

SET @sql = IF(@idx_exists = 0,
    'ALTER TABLE `lessons` ADD INDEX `idx_lessons_classroom_id` (`classroom_id`)',
    'SELECT "✓ Index idx_lessons_classroom_id already exists" AS Status'
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @fk_exists = (
    SELECT COUNT(*) 
    FROM INFORMATION_SCHEMA.KEY_COLUMN_USAGE 
    WHERE TABLE_SCHEMA = 'englishwebsite' 
    AND TABLE_NAME = 'lessons' 
    AND CONSTRAINT_NAME = 'fk_lessons_classroom'
);

SET @sql = IF(@fk_exists = 0,
    'ALTER TABLE `lessons` ADD CONSTRAINT `fk_lessons_classroom` FOREIGN KEY (`classroom_id`) REFERENCES `classes` (`id`) ON DELETE SET NULL',
    'SELECT "✓ Foreign key fk_lessons_classroom already exists" AS Status'
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @col_exists = (
    SELECT COUNT(*) 
    FROM INFORMATION_SCHEMA.COLUMNS 
    WHERE TABLE_SCHEMA = 'englishwebsite' 
    AND TABLE_NAME = 'tests' 
    AND COLUMN_NAME = 'classroom_id'
);

SET @sql = IF(@col_exists = 0,
    'ALTER TABLE `tests` ADD COLUMN `classroom_id` BIGINT DEFAULT NULL AFTER `teacher_id`',
    'SELECT "✓ Column classroom_id already exists in tests table" AS Status'
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @idx_exists = (
    SELECT COUNT(*) 
    FROM INFORMATION_SCHEMA.STATISTICS 
    WHERE TABLE_SCHEMA = 'englishwebsite' 
    AND TABLE_NAME = 'tests' 
    AND INDEX_NAME = 'idx_tests_classroom_id'
);

SET @sql = IF(@idx_exists = 0,
    'ALTER TABLE `tests` ADD INDEX `idx_tests_classroom_id` (`classroom_id`)',
    'SELECT "✓ Index idx_tests_classroom_id already exists" AS Status'
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @fk_exists = (
    SELECT COUNT(*) 
    FROM INFORMATION_SCHEMA.KEY_COLUMN_USAGE 
    WHERE TABLE_SCHEMA = 'englishwebsite' 
    AND TABLE_NAME = 'tests' 
    AND CONSTRAINT_NAME = 'fk_tests_classroom'
);

SET @sql = IF(@fk_exists = 0,
    'ALTER TABLE `tests` ADD CONSTRAINT `fk_tests_classroom` FOREIGN KEY (`classroom_id`) REFERENCES `classes` (`id`) ON DELETE SET NULL',
    'SELECT "✓ Foreign key fk_tests_classroom already exists" AS Status'
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SELECT '✓ Migration completed: classroom_id has been added to lessons and tests tables' AS Status;
