-- Migration: Add announcement field to classes table
-- Date: 2024

USE `englishwebsite`;

-- Add announcement column to classes table
ALTER TABLE `classes` 
ADD COLUMN `announcement` TEXT DEFAULT NULL 
AFTER `created_at`;

-- Add index for better query performance (optional)
-- ALTER TABLE `classes` ADD INDEX `idx_announcement` (`announcement`(255));

SELECT 'Migration completed: announcement field added to classes table' AS Status;

