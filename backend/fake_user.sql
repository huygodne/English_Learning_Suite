-- =============================================
-- 1. THÊM TÀI KHOẢN (ACCOUNTS)
-- ID bắt đầu từ 3 nhé ae
-- =============================================
INSERT INTO accounts (id, username, password, email, full_name, phone_number, role, elo_rating, grammar_proficiency, vocab_proficiency, listening_proficiency, created_at) VALUES
-- 1. Admin (ID 1)
-- (1, 'admin_main', '$2a$10$VFpqrHfjfcz2JHQYw9pQYuMSD.mjCYUudS1oJB7zd77nSgqECv0xi', 'admin@englishsuite.com', 'Nguyễn Quản Trị', '0988111222', 'ADMIN', 2000, 1.0, 1.0, 1.0, NOW()),

(3, 'teacher_loan', '$2a$10$VFpqrHfjfcz2JHQYw9pQYuMSD.mjCYUudS1oJB7zd77nSgqECv0xi', 'loan.le@englishsuite.com', 'Lê Thị Thanh Loan', '0912333444', 'TEACHER', 1800, 0.95, 0.9, 0.92, NOW()),
-- (3, 'teacher_hung', '$2a$10$VFpqrHfjfcz2JHQYw9pQYuMSD.mjCYUudS1oJB7zd77nSgqECv0xi', 'hung.pham@englishsuite.com', 'Phạm Mạnh Hùng', '0905666777', 'TEACHER', 1850, 0.92, 0.95, 0.9, NOW()),
(21, 'teacher_hung', '$2a$10$VFpqrHfjfcz2JHQYw9pQYuMSD.mjCYUudS1oJB7zd77nSgqECv0xi', 'hung.pham@englishsuite.com', 'Phạm Mạnh Hùng', '0905666777', 'TEACHER', 1850, 0.92, 0.95, 0.9, NOW()),
-- 3. Học viên - Nhóm Giỏi (ID 4-8)
(4, 'hoang_nguyen', '$2a$10$VFpqrHfjfcz2JHQYw9pQYuMSD.mjCYUudS1oJB7zd77nSgqECv0xi', 'hoang.nv@gmail.com', 'Nguyễn Văn Hoàng', '0388123456', 'USER', 1450, 0.75, 0.8, 0.7, NOW()),
(5, 'linh_pham', '$2a$10$VFpqrHfjfcz2JHQYw9pQYuMSD.mjCYUudS1oJB7zd77nSgqECv0xi', 'linh.pham@gmail.com', 'Phạm Thùy Linh', '0977888999', 'USER', 1520, 0.8, 0.75, 0.82, NOW()),
(6, 'tuan_tran', '$2a$10$VFpqrHfjfcz2JHQYw9pQYuMSD.mjCYUudS1oJB7zd77nSgqECv0xi', 'tuan.tran@yahoo.com', 'Trần Minh Tuấn', '0913555666', 'USER', 1380, 0.65, 0.7, 0.68, NOW()),
(7, 'huong_le', '$2a$10$VFpqrHfjfcz2JHQYw9pQYuMSD.mjCYUudS1oJB7zd77nSgqECv0xi', 'huong.le89@gmail.com', 'Lê Thu Hương', '0962333111', 'USER', 1600, 0.85, 0.82, 0.8, NOW()),
(8, 'duc_hoang', '$2a$10$VFpqrHfjfcz2JHQYw9pQYuMSD.mjCYUudS1oJB7zd77nSgqECv0xi', 'duc.hm@outlook.com', 'Hoàng Minh Đức', '0355777888', 'USER', 1250, 0.55, 0.6, 0.58, NOW()),

-- 4. Học viên - Nhóm Trung Bình (ID 9-13)
(9, 'mai_nguyen', '$2a$10$VFpqrHfjfcz2JHQYw9pQYuMSD.mjCYUudS1oJB7zd77nSgqECv0xi', 'mai.nguyen@gmail.com', 'Nguyễn Ngọc Mai', '0989000111', 'USER', 1100, 0.45, 0.5, 0.4, NOW()),
(10, 'nam_vu', '$2a$10$VFpqrHfjfcz2JHQYw9pQYuMSD.mjCYUudS1oJB7zd77nSgqECv0xi', 'nam.vu95@gmail.com', 'Vũ Hải Nam', '0933222111', 'USER', 1150, 0.52, 0.55, 0.48, NOW()),
(11, 'thao_trinh', '$2a$10$VFpqrHfjfcz2JHQYw9pQYuMSD.mjCYUudS1oJB7zd77nSgqECv0xi', 'thao.tp@gmail.com', 'Trịnh Phương Thảo', '0366999888', 'USER', 1050, 0.4, 0.45, 0.42, NOW()),
(12, 'dat_thanh', '$2a$10$VFpqrHfjfcz2JHQYw9pQYuMSD.mjCYUudS1oJB7zd77nSgqECv0xi', 'dat.nt@gmail.com', 'Nguyễn Thành Đạt', '0944555666', 'USER', 1180, 0.58, 0.52, 0.55, NOW()),
(13, 'anh_do', '$2a$10$VFpqrHfjfcz2JHQYw9pQYuMSD.mjCYUudS1oJB7zd77nSgqECv0xi', 'anh.dt@gmail.com', 'Đỗ Tuấn Anh', '0888123123', 'USER', 1220, 0.6, 0.58, 0.62, NOW()),

-- 5. Học viên - Nhóm Mới (ID 14-20)
(14, 'trang_huyen', '$2a$10$VFpqrHfjfcz2JHQYw9pQYuMSD.mjCYUudS1oJB7zd77nSgqECv0xi', 'trang.le@gmail.com', 'Lê Huyền Trang', '0909111222', 'USER', 1000, 0.0, 0.0, 0.0, NOW()),
(15, 'huy_quang', '$2a$10$VFpqrHfjfcz2JHQYw9pQYuMSD.mjCYUudS1oJB7zd77nSgqECv0xi', 'huy.bq@gmail.com', 'Bùi Quang Huy', '0912888999', 'USER', 1000, 0.15, 0.2, 0.1, NOW()),
(16, 'nhi_yen', '$2a$10$VFpqrHfjfcz2JHQYw9pQYuMSD.mjCYUudS1oJB7zd77nSgqECv0xi', 'nhi.ty@gmail.com', 'Trần Yến Nhi', '0345678901', 'USER', 1000, 0.0, 0.0, 0.0, NOW()),
(17, 'khoi_minh', '$2a$10$VFpqrHfjfcz2JHQYw9pQYuMSD.mjCYUudS1oJB7zd77nSgqECv0xi', 'khoi.nm@gmail.com', 'Nguyễn Minh Khôi', '0987123456', 'USER', 950, 0.3, 0.35, 0.25, NOW()),
(18, 'tien_pham', '$2a$10$VFpqrHfjfcz2JHQYw9pQYuMSD.mjCYUudS1oJB7zd77nSgqECv0xi', 'tien.pt@gmail.com', 'Phạm Thủy Tiên', '0933444555', 'USER', 1000, 0.2, 0.15, 0.2, NOW()),
(19, 'lam_phuc', '$2a$10$VFpqrHfjfcz2JHQYw9pQYuMSD.mjCYUudS1oJB7zd77nSgqECv0xi', 'lam.dp@gmail.com', 'Đặng Phúc Lâm', '0966777888', 'USER', 980, 0.25, 0.3, 0.2, NOW()),
(20, 'khanh_van', '$2a$10$VFpqrHfjfcz2JHQYw9pQYuMSD.mjCYUudS1oJB7zd77nSgqECv0xi', 'khanh.lv@gmail.com', 'Lê Vân Khánh', '0911222333', 'USER', 1000, 0.05, 0.1, 0.0, NOW())
ON DUPLICATE KEY UPDATE full_name = VALUES(full_name);

-- =============================================
-- 2. THÊM LỚP HỌC
-- Lớp cô Loan (Teacher ID 2)
-- =============================================
INSERT INTO classes (id, class_name, class_code, teacher_id, created_at, announcement) VALUES
(1, 'Lop Co Loan', '9M1K70', 3, NOW(), 'Chào mừng các em đến với lớp học tiếng Anh của cô Loan!'),
(2, 'Lop Thay Hung', '9M1K71', 21, NOW(), '')
ON DUPLICATE KEY UPDATE class_name = VALUES(class_name);

-- =============================================
-- 3. THÊM HỌC VIÊN VÀO LỚP
-- Thêm 9 học viên đầu tiên (ID 4 -> 12)
-- =============================================
INSERT INTO class_members (class_id, account_id, joined_at) VALUES
(1, 4, NOW()), (1, 5, NOW()), (1, 6, NOW()),
(1, 7, NOW()), (1, 8, NOW()), (1, 9, NOW()),
(1, 10, NOW()), (1, 11, NOW()), (1, 12, NOW())
ON DUPLICATE KEY UPDATE joined_at = VALUES(joined_at);
INSERT INTO class_members (class_id, account_id, joined_at) VALUES
(2, 13, NOW()), (2, 14, NOW()), (2, 15, NOW()),
(2, 16, NOW()), (2, 17, NOW()), (2, 18, NOW()),
(2, 19, NOW()), (2, 20, NOW())
ON DUPLICATE KEY UPDATE joined_at = VALUES(joined_at);
-- =============================================
-- 4. THÊM TIẾN ĐỘ BÀI HỌC (LESSON PROGRESS)
-- =============================================

-- NHÓM GIỎI (ID 4-8): Học hết 20 bài, điểm 80-100
INSERT INTO lesson_progress (account_id, lesson_id, score, speaking_score, is_completed, time_spent_seconds, completed_at)
SELECT
    u.id, l.id,
    FLOOR(80 + (RAND() * 20)), -- Score
    FLOOR(75 + (RAND() * 25)), -- Speaking
    1,
    FLOOR(300 + (RAND() * 300)), -- Time
    NOW() - INTERVAL FLOOR(RAND() * 30) DAY
FROM accounts u
JOIN (SELECT 1 as id UNION SELECT 2 UNION SELECT 3 UNION SELECT 4 UNION SELECT 5 UNION SELECT 6 UNION SELECT 7 UNION SELECT 8 UNION SELECT 9 UNION SELECT 10 UNION SELECT 11 UNION SELECT 12 UNION SELECT 13 UNION SELECT 14 UNION SELECT 15 UNION SELECT 16 UNION SELECT 17 UNION SELECT 18 UNION SELECT 19 UNION SELECT 20) l
WHERE u.id BETWEEN 4 AND 8;

-- NHÓM TRUNG BÌNH (ID 9-13): Học 10 bài, điểm 50-80
INSERT INTO lesson_progress (account_id, lesson_id, score, speaking_score, is_completed, time_spent_seconds, completed_at)
SELECT
    u.id, l.id,
    FLOOR(50 + (RAND() * 30)),
    FLOOR(40 + (RAND() * 40)),
    1,
    FLOOR(500 + (RAND() * 300)),
    NOW() - INTERVAL FLOOR(RAND() * 30) DAY
FROM accounts u
JOIN (SELECT 1 as id UNION SELECT 2 UNION SELECT 3 UNION SELECT 4 UNION SELECT 5 UNION SELECT 6 UNION SELECT 7 UNION SELECT 8 UNION SELECT 9 UNION SELECT 10) l
WHERE u.id BETWEEN 9 AND 13;

-- NHÓM MỚI (ID 14-20): Học 3 bài đầu, điểm thấp
INSERT INTO lesson_progress (account_id, lesson_id, score, speaking_score, is_completed, time_spent_seconds, completed_at)
SELECT
    u.id, l.id,
    FLOOR(30 + (RAND() * 30)),
    FLOOR(20 + (RAND() * 30)),
    1,
    FLOOR(800 + (RAND() * 400)),
    NOW() - INTERVAL FLOOR(RAND() * 30) DAY
FROM accounts u
JOIN (SELECT 1 as id UNION SELECT 2 UNION SELECT 3) l
WHERE u.id BETWEEN 14 AND 20;

-- =============================================
-- 5. THÊM TIẾN ĐỘ BÀI KIỂM TRA (TEST PROGRESS)
-- =============================================

-- NHÓM GIỎI (ID 4-8): Làm 5 bài test
INSERT INTO test_progress (account_id, test_id, score, time_spent_seconds, completed_at)
SELECT
    u.id, t.id,
    FLOOR(80 + (RAND() * 20)),
    FLOOR(1200 + (RAND() * 600)),
    NOW() - INTERVAL FLOOR(RAND() * 30) DAY
FROM accounts u
JOIN (SELECT 1 as id UNION SELECT 2 UNION SELECT 3 UNION SELECT 4 UNION SELECT 5) t
WHERE u.id BETWEEN 4 AND 8;

-- NHÓM TRUNG BÌNH (ID 9-13): Làm 2 bài test
INSERT INTO test_progress (account_id, test_id, score, time_spent_seconds, completed_at)
SELECT
    u.id, t.id,
    FLOOR(50 + (RAND() * 30)),
    FLOOR(1500 + (RAND() * 500)),
    NOW() - INTERVAL FLOOR(RAND() * 30) DAY
FROM accounts u
JOIN (SELECT 1 as id UNION SELECT 2) t
WHERE u.id BETWEEN 9 AND 13;

-- NHÓM MỚI (ID 14-20): Chưa làm test nào (hoặc làm test 1 điểm thấp)
INSERT INTO test_progress (account_id, test_id, score, time_spent_seconds, completed_at)
SELECT
    u.id, 1,
    FLOOR(20 + (RAND() * 30)),
    FLOOR(2000 + (RAND() * 500)),
    NOW() - INTERVAL FLOOR(RAND() * 30) DAY
FROM accounts u
WHERE u.id BETWEEN 14 AND 20;