# Phân tích Chuỗi Ngày Học (Streak) và XP

## 📊 TÓM TẮT

### ❌ Streak và XP KHÔNG được lưu trực tiếp vào database
- **Streak**: Được tính toán động từ dữ liệu `lesson_progress.completed_at`
- **XP**: Được tính toán động từ số bài học/test đã hoàn thành
- **Level**: Được tính từ XP (chỉ ở frontend)

---

## 🔥 CHUỖI NGÀY HỌC (STREAK)

### Dữ liệu nguồn trong Database
- **Bảng**: `lesson_progress`
- **Cột quan trọng**: 
  - `completed_at` (DATETIME) - Ngày giờ hoàn thành bài học
  - `is_completed` (BOOLEAN) - Đánh dấu bài học đã hoàn thành

### Cách tính toán (Backend) - ✅ ĐÃ CẬP NHẬT
**File**: `backend/src/main/java/com/ptit/englishlearningsuite/service/UserProgressService.java`

**Trước đây**: Chỉ tính từ lesson
```java
private LocalDateStreak computeStreak(List<LessonProgress> progresses) {
```

**Hiện tại**: Tính từ cả lesson và test
```java
private LocalDateStreak computeStreak(List<LessonProgress> lessonProgresses, List<TestProgress> testProgresses) {
    // 1. Lấy tất cả các ngày hoàn thành từ lesson
    Set<LocalDate> completionDates = lessonProgresses.stream()
        .filter(LessonProgress::isCompleted)
        .map(LessonProgress::getCompletedAt)
        .filter(Objects::nonNull)
        .map(LocalDate::from)
        .collect(Collectors.toSet());

    // 2. Thêm các ngày hoàn thành từ test
    Set<LocalDate> testCompletionDates = testProgresses.stream()
        .map(TestProgress::getCompletedAt)
        .filter(Objects::nonNull)
        .map(LocalDate::from)
        .collect(Collectors.toSet());
    
    // 3. Gộp cả hai set (chỉ cần có ít nhất 1 hoạt động trong ngày là được tính)
    completionDates.addAll(testCompletionDates);

    // 2. Tính longest streak (chuỗi dài nhất trong lịch sử)
    int longest = 0;
    int currentRun = 0;
    LocalDate previousDate = null;
    
    List<LocalDate> sortedDates = completionDates.stream()
        .sorted()
        .collect(Collectors.toList());
    
    for (LocalDate date : sortedDates) {
        if (previousDate == null || previousDate.plusDays(1).equals(date)) {
            currentRun++; // Ngày liên tiếp
        } else {
            currentRun = 1; // Bắt đầu chuỗi mới
        }
        longest = Math.max(longest, currentRun);
        previousDate = date;
    }

    // 3. Tính current streak (chuỗi hiện tại)
    int currentStreak = 0;
    if (!completionDates.isEmpty()) {
        LocalDate today = LocalDate.now();
        LocalDate pointer;
        
        // Bắt đầu từ hôm nay hoặc hôm qua
        if (completionDates.contains(today)) {
            pointer = today;
        } else if (completionDates.contains(today.minusDays(1))) {
            pointer = today.minusDays(1);
        } else {
            return new LocalDateStreak(0, longest); // Không có streak
        }
        
        // Đếm ngược về quá khứ
        while (completionDates.contains(pointer)) {
            currentStreak++;
            pointer = pointer.minusDays(1);
        }
    }

    return new LocalDateStreak(currentStreak, longest);
}
```

### Logic tính streak:
1. **Longest Streak**: Chuỗi ngày liên tiếp dài nhất trong toàn bộ lịch sử
2. **Current Streak**: Chuỗi ngày liên tiếp tính từ hôm nay/hôm qua về quá khứ
   - Nếu hôm nay có hoàn thành → bắt đầu từ hôm nay
   - Nếu hôm qua có hoàn thành → bắt đầu từ hôm qua
   - Nếu không có trong 2 ngày gần nhất → streak = 0

### Dữ liệu trả về
- **DTO**: `UserProgressSummaryDTO`
  - `currentStreak` (int) - Chuỗi ngày học hiện tại (từ cả lesson và test)
  - `longestStreak` (int) - Chuỗi ngày học dài nhất trong lịch sử
  - `totalXp` (long) - ✅ MỚI: Tổng XP
  - `currentLevel` (int) - ✅ MỚI: Level hiện tại
  - `xpInCurrentLevel` (int) - ✅ MỚI: XP trong level hiện tại
  - `xpToNextLevel` (int) - ✅ MỚI: XP cần để lên level tiếp theo

---

## ⭐ XP (EXPERIENCE POINTS)

### ⚠️ CÓ 2 CÔNG THỨC KHÁC NHAU

#### 1. Backend (StatisticsService - Leaderboard) - ✅ ĐÃ CẬP NHẬT
**File**: `backend/src/main/java/com/ptit/englishlearningsuite/service/StatisticsService.java`

**Trước đây**:
```java
// Công thức XP đơn giản: mỗi bài học hoàn thành = 10 XP, mỗi bài kiểm tra = 20 XP
long xp = completedLessonsCount * 10L + userTests.size() * 20L;
```

**Hiện tại** (thống nhất với frontend):
```java
// Công thức XP thống nhất: completedLessons * 120 + averageTestScore * 4
double avgTestScore = userTests.isEmpty() ? 0.0 : userTests.stream()
        .mapToInt(TestProgress::getScore)
        .average()
        .orElse(0.0);
long xp = completedLessonsCount * 120L + Math.round(avgTestScore * 4);
```

**Dữ liệu nguồn**:
- `lesson_progress.is_completed = TRUE` → đếm số bài học hoàn thành
- `test_progress.score` → tính điểm trung bình test

#### 2. Frontend (ProfilePage) - ✅ ĐÃ CẬP NHẬT
**File**: `frontend/src/pages/ProfilePage.tsx`

**Trước đây** (tính toán local):
```typescript
const totalXP = completedLessons * 120 + Math.round(averageTestScore * 4);
```

**Hiện tại** (sử dụng từ backend):
```typescript
const totalXP = summary?.totalXp ?? (completedLessons * 120 + Math.round(averageTestScore * 4));
const currentLevel = summary?.currentLevel ?? (Math.floor(totalXP / 1000) + 1);
const xpInCurrentLevel = summary?.xpInCurrentLevel ?? (totalXP % 1000);
const xpToNextLevel = summary?.xpToNextLevel ?? (1000 - xpInCurrentLevel);
```

**Công thức thống nhất**:
- Mỗi bài học hoàn thành = **120 XP**
- Điểm trung bình test × 4 = XP từ test
- Level = `Math.floor(totalXP / 1000) + 1`
- Mỗi level cần 1000 XP

### Dữ liệu nguồn trong Database
- **Bảng**: `lesson_progress`
  - `is_completed` (BOOLEAN) - Đếm số bài học hoàn thành
- **Bảng**: `test_progress`
  - `score` (INT) - Để tính điểm trung bình
  - Số lượng test đã làm

---

## 💾 NHỮNG GÌ LIÊN QUAN ĐẾN DATABASE CẦN GIỮ LẠI

### ✅ Dữ liệu QUAN TRỌNG trong Database

#### 1. Bảng `lesson_progress`
```sql
CREATE TABLE `lesson_progress` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `account_id` BIGINT NOT NULL,
  `lesson_id` BIGINT NOT NULL,
  `score` INT DEFAULT 0,
  `speaking_score` INT DEFAULT NULL,
  `is_completed` BOOLEAN DEFAULT FALSE,
  `time_spent_seconds` INT DEFAULT NULL,
  `completed_at` DATETIME DEFAULT NULL,  -- ⭐ QUAN TRỌNG: Dùng để tính streak
  PRIMARY KEY (`id`),
  UNIQUE KEY `unique_account_lesson` (`account_id`, `lesson_id`)
);
```

**Cột quan trọng cho Streak/XP**:
- ✅ `is_completed` - Đánh dấu bài học đã hoàn thành
- ✅ `completed_at` - **NGÀY HOÀN THÀNH** (quan trọng nhất cho streak)
- ✅ `score` - Điểm số bài học
- ✅ `time_spent_seconds` - Thời gian học (có thể dùng cho thống kê)

#### 2. Bảng `test_progress`
```sql
CREATE TABLE `test_progress` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `account_id` BIGINT NOT NULL,
  `test_id` BIGINT NOT NULL,
  `score` INT DEFAULT 0,
  `time_spent_seconds` INT DEFAULT NULL,
  `completed_at` DATETIME DEFAULT NULL,  -- ⭐ Có thể dùng để tính streak cho test
  PRIMARY KEY (`id`)
);
```

**Cột quan trọng cho XP**:
- ✅ `score` - Điểm số test (để tính XP và điểm trung bình)
- ✅ `completed_at` - Có thể mở rộng để tính streak cho test

#### 3. Bảng `accounts`
```sql
CREATE TABLE `accounts` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `username` VARCHAR(255) NOT NULL UNIQUE,
  `elo_rating` INT DEFAULT 1500,
  `grammar_proficiency` DOUBLE DEFAULT 0.0,
  `vocab_proficiency` DOUBLE DEFAULT 0.0,
  `listening_proficiency` DOUBLE DEFAULT 0.0,
  ...
);
```

**Lưu ý**: Không có cột `xp`, `level`, `current_streak`, `longest_streak` trong bảng này.

---

## 🔧 KHUYẾN NGHỊ

### Nếu muốn lưu Streak và XP vào Database:

#### Option 1: Thêm cột vào bảng `accounts`
```sql
ALTER TABLE `accounts` 
ADD COLUMN `total_xp` BIGINT DEFAULT 0,
ADD COLUMN `current_level` INT DEFAULT 1,
ADD COLUMN `current_streak` INT DEFAULT 0,
ADD COLUMN `longest_streak` INT DEFAULT 0,
ADD COLUMN `last_streak_date` DATE DEFAULT NULL;
```

**Ưu điểm**:
- Truy vấn nhanh hơn (không cần tính toán mỗi lần)
- Có thể cập nhật khi hoàn thành bài học/test

**Nhược điểm**:
- Phải đồng bộ khi dữ liệu thay đổi
- Có thể không nhất quán nếu cập nhật sai

#### Option 2: Giữ nguyên (tính toán động)
**Ưu điểm**:
- Luôn chính xác (tính từ dữ liệu thực tế)
- Không cần đồng bộ
- Dữ liệu nguồn đã có sẵn

**Nhược điểm**:
- Phải tính toán mỗi lần truy vấn
- Có thể chậm nếu có nhiều dữ liệu

### ✅ ĐÃ SỬA

1. **Công thức XP đã được thống nhất**:
   - **Công thức mới (thống nhất)**: `completedLessons * 120 + averageTestScore * 4`
   - Backend: `UserProgressService` và `StatisticsService` đã cập nhật
   - Frontend: `ProfilePage` sử dụng XP từ backend
   - Level: `Math.floor(totalXP / 1000) + 1` (mỗi level cần 1000 XP)

2. **Streak đã được mở rộng để tính cả test**:
   - `computeStreak()` bây giờ nhận cả `List<LessonProgress>` và `List<TestProgress>`
   - Streak được tính từ các ngày có hoàn thành ít nhất 1 bài học HOẶC 1 test
   - Logic: Nếu một ngày có hoàn thành lesson hoặc test → ngày đó được tính vào streak

---

## 📝 TÓM TẮT DỮ LIỆU CẦN GIỮ LẠI

### ✅ BẮT BUỘC (Để tính Streak/XP)
- `lesson_progress.is_completed`
- `lesson_progress.completed_at` ⭐ **QUAN TRỌNG NHẤT**
- `test_progress.score`
- `test_progress.completed_at` (nếu muốn mở rộng streak cho test)

### ✅ NÊN GIỮ (Cho thống kê)
- `lesson_progress.time_spent_seconds`
- `test_progress.time_spent_seconds`
- `lesson_progress.score`
- `test_progress.completed_at`

### ❌ KHÔNG CẦN (Cho Streak/XP)
- Các cột khác không liên quan đến việc tính streak/XP

---

## 🎯 KẾT LUẬN

1. **Streak và XP KHÔNG lưu vào database** - chỉ tính toán động
2. **Dữ liệu nguồn đã có đầy đủ** trong `lesson_progress` và `test_progress`
3. **✅ ĐÃ THỐNG NHẤT công thức XP** giữa backend và frontend
   - Công thức: `completedLessons * 120 + averageTestScore * 4`
   - Backend tính và trả về trong `UserProgressSummaryDTO`
   - Frontend sử dụng XP từ backend
4. **✅ ĐÃ MỞ RỘNG streak** để tính từ cả lesson và test
   - Streak được tính từ các ngày có hoàn thành ít nhất 1 bài học HOẶC 1 test
5. **Có thể tối ưu** bằng cách lưu cache vào database nếu cần hiệu năng cao

