-- Script kiểm tra database sau khi setup
-- Chạy lệnh: mysql -u root -p < check_database.sql

USE englishwebsite;

-- Kiểm tra số lượng bảng
SELECT '=== KIỂM TRA BẢNG ===' AS '';
SELECT COUNT(*) as total_tables 
FROM information_schema.tables 
WHERE table_schema = 'englishwebsite';

-- Kiểm tra số lượng bài học
SELECT '=== KIỂM TRA BÀI HỌC ===' AS '';
SELECT COUNT(*) as total_lessons FROM lessons;
SELECT id, lesson_number, level, name, difficulty_rating, is_active 
FROM lessons 
ORDER BY id 
LIMIT 5;

-- Kiểm tra số lượng bài kiểm tra
SELECT '=== KIỂM TRA BÀI KIỂM TRA ===' AS '';
SELECT COUNT(*) as total_tests FROM tests;
SELECT id, name, level, difficulty_rating 
FROM tests 
ORDER BY id 
LIMIT 5;

-- Kiểm tra từ vựng
SELECT '=== KIỂM TRA TỪ VỰNG ===' AS '';
SELECT COUNT(*) as total_vocabularies FROM vocabularies;
SELECT COUNT(*) as vocab_in_lesson_1 
FROM vocabularies 
WHERE lesson_id = 1;

-- Kiểm tra câu hỏi
SELECT '=== KIỂM TRA CÂU HỎI ===' AS '';
SELECT COUNT(*) as total_questions FROM questions;
SELECT COUNT(*) as questions_in_test_1 
FROM questions 
WHERE test_id = 1;

-- Kiểm tra tài khoản
SELECT '=== KIỂM TRA TÀI KHOẢN ===' AS '';
SELECT COUNT(*) as total_accounts FROM accounts;
SELECT id, username, role, elo_rating 
FROM accounts;

-- Kiểm tra cấu trúc bảng lessons
SELECT '=== KIỂM TRA CẤU TRÚC BẢNG LESSONS ===' AS '';
DESCRIBE lessons;

-- Kiểm tra cấu trúc bảng tests
SELECT '=== KIỂM TRA CẤU TRÚC BẢNG TESTS ===' AS '';
DESCRIBE tests;

-- Tổng kết
SELECT '=== TỔNG KẾT ===' AS '';
SELECT 
    (SELECT COUNT(*) FROM accounts) as accounts,
    (SELECT COUNT(*) FROM lessons) as lessons,
    (SELECT COUNT(*) FROM tests) as tests,
    (SELECT COUNT(*) FROM vocabularies) as vocabularies,
    (SELECT COUNT(*) FROM questions) as questions;



