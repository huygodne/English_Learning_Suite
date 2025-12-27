-- Script để kiểm tra và sửa các lớp học có teacher_id không đúng
-- Giải quyết lỗi 403 khi truy cập thống kê lớp học

USE englishwebsite;

-- ============================================================
-- BƯỚC 1: KIỂM TRA CÁC LỚP HỌC VÀ GIÁO VIÊN CỦA CHÚNG
-- ============================================================
SELECT '=== KIỂM TRA LỚP HỌC VÀ GIÁO VIÊN ===' AS Status;

SELECT 
    c.id AS class_id,
    c.class_name,
    c.class_code,
    c.teacher_id,
    t.id AS teacher_account_id,
    t.username AS teacher_username,
    t.full_name AS teacher_full_name,
    t.role AS teacher_role,
    CASE 
        WHEN c.teacher_id IS NULL THEN 'ERROR: teacher_id is NULL'
        WHEN t.id IS NULL THEN 'ERROR: Teacher account not found'
        WHEN t.role != 'TEACHER' AND t.role != 'ADMIN' THEN 'ERROR: Teacher role is not TEACHER or ADMIN'
        ELSE 'OK'
    END AS status
FROM classes c
LEFT JOIN accounts t ON c.teacher_id = t.id
ORDER BY c.id;

-- ============================================================
-- BƯỚC 2: TÌM CÁC LỚP HỌC CÓ VẤN ĐỀ
-- ============================================================
SELECT '=== CÁC LỚP HỌC CÓ VẤN ĐỀ ===' AS Status;

SELECT 
    c.id AS class_id,
    c.class_name,
    c.class_code,
    c.teacher_id,
    CASE 
        WHEN c.teacher_id IS NULL THEN 'teacher_id is NULL'
        WHEN t.id IS NULL THEN 'Teacher account not found'
        WHEN t.role != 'TEACHER' AND t.role != 'ADMIN' THEN CONCAT('Teacher role is: ', t.role)
        ELSE 'Unknown issue'
    END AS issue
FROM classes c
LEFT JOIN accounts t ON c.teacher_id = t.id
WHERE c.teacher_id IS NULL 
   OR t.id IS NULL 
   OR (t.role != 'TEACHER' AND t.role != 'ADMIN');

-- ============================================================
-- BƯỚC 3: TÌM TÀI KHOẢN TEACHER ĐẦU TIÊN ĐỂ GÁN LẠI
-- ============================================================
SELECT '=== TÀI KHOẢN TEACHER CÓ SẴN ===' AS Status;

SELECT id, username, full_name, role
FROM accounts
WHERE role = 'TEACHER' OR role = 'ADMIN'
ORDER BY id
LIMIT 5;

-- ============================================================
-- BƯỚC 4: SỬA CÁC LỚP HỌC CÓ teacher_id NULL
-- Gán cho teacher đầu tiên có role TEACHER hoặc ADMIN
-- ============================================================
SELECT '=== SỬA CÁC LỚP HỌC CÓ teacher_id NULL ===' AS Status;

-- Tìm teacher đầu tiên
SET @first_teacher_id = (
    SELECT id FROM accounts 
    WHERE role = 'TEACHER' OR role = 'ADMIN' 
    ORDER BY id 
    LIMIT 1
);

-- Cập nhật các lớp học có teacher_id NULL
UPDATE classes
SET teacher_id = @first_teacher_id
WHERE teacher_id IS NULL;

SELECT CONCAT('Đã gán ', ROW_COUNT(), ' lớp học cho teacher ID: ', @first_teacher_id) AS Result;

-- ============================================================
-- BƯỚC 5: SỬA CÁC LỚP HỌC CÓ teacher_id KHÔNG TỒN TẠI
-- ============================================================
SELECT '=== SỬA CÁC LỚP HỌC CÓ teacher_id KHÔNG TỒN TẠI ===' AS Status;

UPDATE classes c
LEFT JOIN accounts t ON c.teacher_id = t.id
SET c.teacher_id = (
    SELECT id FROM accounts 
    WHERE role = 'TEACHER' OR role = 'ADMIN' 
    ORDER BY id 
    LIMIT 1
)
WHERE c.teacher_id IS NOT NULL 
  AND t.id IS NULL;

SELECT CONCAT('Đã sửa ', ROW_COUNT(), ' lớp học có teacher_id không tồn tại') AS Result;

-- ============================================================
-- BƯỚC 6: KIỂM TRA LẠI SAU KHI SỬA
-- ============================================================
SELECT '=== KIỂM TRA LẠI SAU KHI SỬA ===' AS Status;

SELECT 
    c.id AS class_id,
    c.class_name,
    c.class_code,
    c.teacher_id,
    t.username AS teacher_username,
    t.full_name AS teacher_full_name,
    t.role AS teacher_role,
    CASE 
        WHEN c.teacher_id IS NULL THEN 'ERROR: teacher_id is still NULL'
        WHEN t.id IS NULL THEN 'ERROR: Teacher account still not found'
        WHEN t.role != 'TEACHER' AND t.role != 'ADMIN' THEN 'ERROR: Teacher role is not TEACHER or ADMIN'
        ELSE 'OK - Fixed'
    END AS status
FROM classes c
LEFT JOIN accounts t ON c.teacher_id = t.id
ORDER BY c.id;

-- ============================================================
-- BƯỚC 7: HIỂN THỊ TẤT CẢ LỚP HỌC CỦA MỖI TEACHER
-- ============================================================
SELECT '=== DANH SÁCH LỚP HỌC THEO GIÁO VIÊN ===' AS Status;

SELECT 
    t.id AS teacher_id,
    t.username AS teacher_username,
    t.full_name AS teacher_full_name,
    COUNT(c.id) AS total_classes,
    GROUP_CONCAT(CONCAT(c.id, ':', c.class_name) SEPARATOR ', ') AS classes
FROM accounts t
LEFT JOIN classes c ON c.teacher_id = t.id
WHERE t.role = 'TEACHER' OR t.role = 'ADMIN'
GROUP BY t.id, t.username, t.full_name
ORDER BY t.id;

SELECT '=== HOÀN TẤT ===' AS Status;
SELECT 'Nếu vẫn gặp lỗi 403, hãy đảm bảo bạn đang đăng nhập với tài khoản là chủ sở hữu của lớp học.' AS Note;


