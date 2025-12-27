# Hướng dẫn sửa lỗi "Bạn không có quyền truy cập" cho tài khoản TEACHER

## Vấn đề
Tài khoản TEACHER không thể truy cập các endpoint quản lý lớp học với lỗi "Bạn không có quyền truy cập".

## Nguyên nhân
1. Role trong database không đúng format (có thể có khoảng trắng, chữ thường, v.v.)
2. Authentication không được set đúng cách trong JWT filter

## Giải pháp

### Bước 1: Chạy script SQL để sửa role
```bash
mysql -u root -p englishwebsite < fix_teacher_roles.sql
```

Hoặc chạy trực tiếp trong MySQL:
```sql
USE englishwebsite;

-- Kiểm tra các tài khoản TEACHER
SELECT id, username, full_name, role FROM accounts WHERE UPPER(TRIM(role)) = 'TEACHER';

-- Cập nhật tất cả role TEACHER về đúng format
UPDATE accounts
SET role = 'TEACHER'
WHERE UPPER(TRIM(role)) = 'TEACHER' OR role LIKE '%TEACHER%';

-- Kiểm tra lại
SELECT id, username, full_name, role FROM accounts WHERE role = 'TEACHER';
```

### Bước 2: Kiểm tra tài khoản TEACHER
Đảm bảo có ít nhất một tài khoản TEACHER:
- Username: `teacher1`
- Password: `password` (hoặc password đã được hash)
- Role: `TEACHER` (phải là chữ in hoa, không có khoảng trắng)

### Bước 3: Kiểm tra JWT Token
Khi đăng nhập, đảm bảo:
1. Token được tạo đúng cách
2. Role được include trong token hoặc được load từ database khi validate token
3. CustomUserDetailsService trả về authority với format `ROLE_TEACHER`

### Bước 4: Kiểm tra Logs
Khi gặp lỗi, kiểm tra logs backend để xem:
- `CustomUserDetailsService - Authority: ROLE_TEACHER`
- `ClassService.getCurrentAccount - Role: TEACHER`
- `ClassController.getMyClassrooms - Authorities: [ROLE_TEACHER]`

## Các thay đổi đã thực hiện

1. **ClassService.java**: 
   - Normalize role thành uppercase và trim whitespace
   - Thêm logging để debug
   - Cải thiện error messages

2. **ClassController.java**:
   - Cải thiện error handling
   - Thêm logging chi tiết

3. **CustomUserDetailsService.java**:
   - Đã có logic normalize role thành uppercase và thêm prefix `ROLE_`

## Kiểm tra nhanh

1. Đăng nhập với tài khoản TEACHER
2. Kiểm tra token trong localStorage có chứa JWT token
3. Gọi API `/api/classes/my-classrooms` và kiểm tra response
4. Xem logs backend để xác định vấn đề

## Tạo tài khoản TEACHER mới

Nếu cần tạo tài khoản TEACHER mới:
```sql
INSERT INTO accounts (username, password, full_name, role, elo_rating, grammar_proficiency, vocab_proficiency, listening_proficiency, created_at) 
VALUES ('teacher_new', '$2a$10$g.jV/nAGUS2yY.4qBNo5fedTfXG9nprb3s1gMCXtE7gdwOBweVjCe', 'Giáo viên Mới', 'TEACHER', 1500, 0.0, 0.0, 0.0, NOW());
```

Lưu ý: Password hash trên là cho password `password`. Nếu muốn password khác, cần hash bằng BCrypt.


