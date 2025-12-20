# Hướng dẫn Setup Database (Đã sửa lỗi)

## ⚠️ QUAN TRỌNG: Sau khi sửa file SQL, bạn CẦN chạy lại database!

### Bước 1: Chạy lại Database Structure

```bash
# Windows (PowerShell hoặc Command Prompt)
mysql -u root -p < backend\01_database_structure.sql

# Linux/Mac
mysql -u root -p < backend/01_database_structure.sql
```

### Bước 2: Chạy lại Database Data

```bash
# Windows
mysql -u root -p < backend\02_database_data.sql

# Linux/Mac
mysql -u root -p < backend/02_database_data.sql
```

### Bước 3: Kiểm tra dữ liệu đã được import

Chạy các lệnh SQL sau để kiểm tra:

```sql
USE englishwebsite;

-- Kiểm tra số lượng bài học
SELECT COUNT(*) as total_lessons FROM lessons;
-- Kết quả mong đợi: 25

-- Kiểm tra số lượng bài kiểm tra
SELECT COUNT(*) as total_tests FROM tests;
-- Kết quả mong đợi: 15

-- Kiểm tra bài học đầu tiên
SELECT id, lesson_number, level, name, difficulty_rating, is_active 
FROM lessons 
WHERE id = 1;

-- Kiểm tra bài kiểm tra đầu tiên
SELECT id, name, level, difficulty_rating 
FROM tests 
WHERE id = 1;

-- Kiểm tra từ vựng của bài học 1
SELECT COUNT(*) as vocab_count FROM vocabularies WHERE lesson_id = 1;
```

### Bước 4: Khởi động lại Backend

Sau khi chạy lại database, **khởi động lại backend server**:

```bash
cd backend
mvn spring-boot:run
```

### Bước 5: Kiểm tra API

Sau khi backend chạy, kiểm tra API:

```bash
# Kiểm tra danh sách bài học
curl http://localhost:8080/api/lessons

# Kiểm tra chi tiết bài học 1
curl http://localhost:8080/api/lessons/1

# Kiểm tra danh sách bài kiểm tra
curl http://localhost:8080/api/tests

# Kiểm tra chi tiết bài kiểm tra 1
curl http://localhost:8080/api/tests/1
```

## 🔍 Troubleshooting

### Lỗi: "Lesson not found" hoặc "Test not found"

**Nguyên nhân:** Database chưa có dữ liệu hoặc chưa chạy lại sau khi sửa.

**Giải pháp:**
1. Chạy lại cả 2 file SQL (structure và data)
2. Kiểm tra dữ liệu bằng các lệnh SQL ở Bước 3
3. Khởi động lại backend

### Lỗi: "Foreign key constraint fails"

**Nguyên nhân:** File SQL bị chạy không đầy đủ hoặc thứ tự sai.

**Giải pháp:**
1. Chạy lại `01_database_structure.sql` trước
2. Sau đó chạy `02_database_data.sql`
3. Đảm bảo cả 2 file chạy thành công (không có lỗi)

### Lỗi: "Table doesn't exist"

**Nguyên nhân:** File structure chưa được chạy.

**Giải pháp:**
1. Chạy `01_database_structure.sql` trước
2. Kiểm tra bằng: `SHOW TABLES;` trong MySQL

## 📝 Lưu ý

- **Luôn chạy structure trước, data sau**
- **Sau khi sửa file SQL, PHẢI chạy lại cả 2 file**
- **Khởi động lại backend sau khi chạy lại database**
- **Kiểm tra dữ liệu bằng SQL queries trước khi test API**

## ✅ Checklist

- [ ] Đã chạy `01_database_structure.sql`
- [ ] Đã chạy `02_database_data.sql`
- [ ] Đã kiểm tra dữ liệu bằng SQL queries
- [ ] Đã khởi động lại backend
- [ ] Đã test API endpoints
- [ ] Frontend có thể load bài học và bài kiểm tra



