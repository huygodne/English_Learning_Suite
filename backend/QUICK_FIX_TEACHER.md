# Sửa lỗi "Bạn không có quyền truy cập" cho TEACHER - Hướng dẫn nhanh

## Vấn đề
Đã đăng nhập thành công với tài khoản TEACHER nhưng vẫn bị lỗi "Bạn không có quyền truy cập" khi tạo lớp học.

## Giải pháp nhanh

### Bước 1: Chạy script SQL để sửa role trong database
```bash
mysql -u root -p englishwebsite < backend/fix_teacher_roles.sql
```

Hoặc chạy trực tiếp trong MySQL:
```sql
USE englishwebsite;

-- Sửa role cho tài khoản teacher1
UPDATE accounts SET role = 'TEACHER' WHERE username = 'teacher1';

-- Kiểm tra
SELECT id, username, role FROM accounts WHERE username = 'teacher1';
-- Phải thấy: role = 'TEACHER' (chính xác, không có khoảng trắng)
```

### Bước 2: Restart backend server
Sau khi sửa database, restart backend để áp dụng thay đổi.

### Bước 3: Đăng nhập lại
1. Đăng xuất khỏi ứng dụng
2. Xóa token trong localStorage (F12 -> Application -> Local Storage -> xóa token)
3. Đăng nhập lại với:
   - Username: `teacher1`
   - Password: `password`

### Bước 4: Kiểm tra
Sau khi đăng nhập, gọi API debug để kiểm tra role:
```
GET /api/auth/debug/role
```

Response phải có:
- `authorities`: `["ROLE_TEACHER"]`
- `databaseRole`: `"TEACHER"`

## Các thay đổi đã thực hiện

1. **Thay thế @PreAuthorize bằng kiểm tra thủ công**: Để có error message rõ ràng hơn
2. **Cải thiện logging**: Để dễ debug vấn đề
3. **Normalize role**: Tự động trim và uppercase role trước khi so sánh

## Nếu vẫn không hoạt động

1. Kiểm tra logs backend khi đăng nhập, tìm dòng:
   ```
   CustomUserDetailsService - Authority: ROLE_TEACHER
   ```

2. Kiểm tra logs khi gọi API `/api/classes/my-classrooms`, tìm:
   ```
   ClassController.getMyClassrooms - Authorities: [ROLE_TEACHER]
   ```

3. Nếu không thấy `ROLE_TEACHER`, có thể:
   - Role trong database không đúng (có khoảng trắng, ký tự đặc biệt)
   - JWT token cũ chưa được refresh
   - Cần đăng xuất và đăng nhập lại

## Test nhanh

Sau khi sửa, thử tạo lớp học:
```bash
POST /api/classes
Headers: Authorization: Bearer <token>
Body: { "name": "Lớp test" }
```

Nếu thành công, bạn sẽ nhận được response với `classCode` 6 ký tự.


