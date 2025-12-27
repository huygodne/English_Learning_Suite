-- Script để kiểm tra và sửa các tài khoản TEACHER
-- Đảm bảo tất cả tài khoản TEACHER có role đúng format

USE englishwebsite;

-- Bước 1: Kiểm tra các tài khoản có role TEACHER (trước khi sửa)
SELECT id, username, full_name, role, 
       LENGTH(role) as role_length,
       UPPER(TRIM(role)) as normalized_role,
       HEX(role) as role_hex
FROM accounts
WHERE UPPER(TRIM(role)) = 'TEACHER' OR role LIKE '%TEACHER%' OR role LIKE '%teacher%';

-- Bước 2: Xóa các khoảng trắng và ký tự đặc biệt, chuẩn hóa về TEACHER
UPDATE accounts
SET role = 'TEACHER'
WHERE UPPER(TRIM(role)) = 'TEACHER' 
   OR UPPER(TRIM(role)) LIKE '%TEACHER%'
   OR role LIKE '%teacher%'
   OR role LIKE '%Teacher%';

-- Bước 3: Kiểm tra lại sau khi cập nhật
SELECT id, username, full_name, role, LENGTH(role) as role_length
FROM accounts
WHERE role = 'TEACHER';

-- Bước 4: Đảm bảo tài khoản teacher1 có role đúng
UPDATE accounts
SET role = 'TEACHER'
WHERE username = 'teacher1';

-- Bước 5: Kiểm tra cuối cùng
SELECT '=== FINAL CHECK ===' AS Status;
SELECT id, username, full_name, role, 
       CASE 
           WHEN role = 'TEACHER' THEN 'OK'
           ELSE 'ERROR - Role is not TEACHER'
       END AS status
FROM accounts
WHERE username = 'teacher1' OR role = 'TEACHER';

SELECT 'Teacher roles fixed successfully!' AS Status;

