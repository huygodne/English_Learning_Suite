package com.ptit.englishlearningsuite.controller;

import com.ptit.englishlearningsuite.dto.ClassMemberDTO;
import com.ptit.englishlearningsuite.dto.ClassroomDTO;
import com.ptit.englishlearningsuite.dto.ClassroomLeaderboardDTO;
import com.ptit.englishlearningsuite.dto.CreateClassroomRequest;
import com.ptit.englishlearningsuite.dto.JoinClassroomRequest;
import com.ptit.englishlearningsuite.service.UserProgressService;
import com.ptit.englishlearningsuite.entity.Account;
import com.ptit.englishlearningsuite.entity.ClassMember;
import com.ptit.englishlearningsuite.entity.Classroom;
import com.ptit.englishlearningsuite.exception.ClassAlreadyJoinedException;
import com.ptit.englishlearningsuite.exception.ClassNotFoundException;
import com.ptit.englishlearningsuite.exception.UnauthorizedRoleException;
import com.ptit.englishlearningsuite.repository.ClassMemberRepository;
import com.ptit.englishlearningsuite.repository.ClassroomRepository;
import com.ptit.englishlearningsuite.service.ClassroomService;
import com.ptit.englishlearningsuite.service.LessonService;
import com.ptit.englishlearningsuite.service.TestService;
import com.ptit.englishlearningsuite.dto.LessonSummaryDTO;
import com.ptit.englishlearningsuite.dto.TestSummaryDTO;
import com.ptit.englishlearningsuite.dto.ClassStatisticsDTO;
import com.ptit.englishlearningsuite.dto.LessonProgressDetailDTO;
import com.ptit.englishlearningsuite.dto.TestProgressDetailDTO;
import com.ptit.englishlearningsuite.repository.LessonProgressRepository;
import com.ptit.englishlearningsuite.repository.TestProgressRepository;
import com.ptit.englishlearningsuite.repository.LessonRepository;
import com.ptit.englishlearningsuite.repository.TestRepository;
import com.ptit.englishlearningsuite.entity.LessonProgress;
import com.ptit.englishlearningsuite.entity.TestProgress;
import com.ptit.englishlearningsuite.entity.Lesson;
import com.ptit.englishlearningsuite.entity.Test;
import com.ptit.englishlearningsuite.util.SecurityUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.HashMap;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
public class ClassroomController {

    @Autowired
    private ClassroomService classroomService;

    @Autowired
    private ClassroomRepository classroomRepository;

    @Autowired
    private ClassMemberRepository classMemberRepository;

    @Autowired
    private LessonService lessonService;

    @Autowired
    private TestService testService;

    @Autowired
    private LessonProgressRepository lessonProgressRepository;

    @Autowired
    private TestProgressRepository testProgressRepository;

    @Autowired
    private LessonRepository lessonRepository;
    
    @Autowired
    private UserProgressService userProgressService;

    @Autowired
    private TestRepository testRepository;

    /**
     * Tạo lớp học mới - Chỉ cho phép TEACHER
     */
    @PostMapping("/classes/create")
    @PreAuthorize("hasRole('TEACHER') or hasRole('ADMIN')")
    public ResponseEntity<?> createClassroom(@RequestBody CreateClassroomRequest request) {
        try {
            Account teacher = SecurityUtils.getAuthenticatedAccount();
            Classroom classroom = classroomService.createClass(request.getName(), teacher);
            ClassroomDTO dto = convertToDTO(classroom);
            return ResponseEntity.ok(dto);
        } catch (UnauthorizedRoleException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Error: " + e.getMessage());
        }
    }

    /**
     * Tham gia lớp học - Chỉ cho phép USER
     */
    @PostMapping("/classes/join")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<?> joinClassroom(@RequestBody JoinClassroomRequest request) {
        try {
            if (request.getClassCode() == null || request.getClassCode().trim().isEmpty()) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Mã lớp không được để trống");
            }

            Account user = SecurityUtils.getAuthenticatedAccount();
            Classroom classroom = classroomService.joinClass(request.getClassCode().trim(), user);
            ClassroomDTO dto = convertToDTO(classroom);
            return ResponseEntity.ok(dto);
        } catch (ClassNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Mã lớp không hợp lệ");
        } catch (ClassAlreadyJoinedException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Bạn đã tham gia lớp học này rồi");
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Error: " + e.getMessage());
        }
    }

    /**
     * Lấy danh sách các lớp do giáo viên hiện tại quản lý
     */
    @GetMapping("/teacher/my-classes")
    @PreAuthorize("hasRole('TEACHER') or hasRole('ADMIN')")
    public ResponseEntity<?> getMyClasses() {
        try {
            Account teacher = SecurityUtils.getAuthenticatedAccount();
            List<Classroom> classrooms = classroomRepository.findAll().stream()
                    .filter(c -> c.getTeacher() != null && c.getTeacher().getId().equals(teacher.getId()))
                    .collect(Collectors.toList());

            List<ClassroomDTO> dtos = classrooms.stream()
                    .map(this::convertToDTO)
                    .collect(Collectors.toList());

            return ResponseEntity.ok(dtos);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error: " + e.getMessage());
        }
    }

    /**
     * Lấy danh sách các lớp học mà user hiện tại đã tham gia (với vai trò học sinh)
     */
    @GetMapping("/classes/my-classrooms")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<?> getMyJoinedClassrooms() {
        try {
            Account user = SecurityUtils.getAuthenticatedAccount();
            List<ClassMember> memberships = classMemberRepository.findByAccount(user);
            
            List<ClassroomDTO> dtos = memberships.stream()
                    .map(ClassMember::getClassroom)
                    .map(this::convertToDTO)
                    .collect(Collectors.toList());
            
            return ResponseEntity.ok(dtos);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error: " + e.getMessage());
        }
    }

    /**
     * Rời khỏi lớp học - Chỉ cho phép USER
     */
    @DeleteMapping("/classes/{classId}/leave")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<?> leaveClassroom(@PathVariable Long classId) {
        try {
            Account user = SecurityUtils.getAuthenticatedAccount();
            Classroom classroom = classroomRepository.findById(classId)
                    .orElseThrow(() -> new ClassNotFoundException("Class not found with id: " + classId));
            
            // Tìm bản ghi ClassMember
            ClassMember member = classMemberRepository.findByClassroom(classroom).stream()
                    .filter(m -> m.getAccount().getId().equals(user.getId()))
                    .findFirst()
                    .orElseThrow(() -> new RuntimeException("You are not a member of this class"));
            
            // Xóa bản ghi
            classMemberRepository.delete(member);
            
            return ResponseEntity.ok("Đã rời khỏi lớp học thành công");
        } catch (ClassNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Error: " + e.getMessage());
        }
    }

    /**
     * Lấy thống kê lớp học - Chỉ cho phép TEACHER (chủ lớp) hoặc ADMIN
     */
    @GetMapping("/teacher/classes/{classId}/statistics")
    @PreAuthorize("hasRole('TEACHER') or hasRole('ADMIN')")
    public ResponseEntity<?> getClassroomStatistics(@PathVariable Long classId) {
        try {
            Account teacher = SecurityUtils.getAuthenticatedAccount();
            
            // Debug logging
            System.out.println("getClassroomStatistics - Teacher ID: " + teacher.getId() + ", Role: " + teacher.getRole());
            
            Classroom classroom = classroomRepository.findById(classId)
                    .orElseThrow(() -> new ClassNotFoundException("Class not found with id: " + classId));

            // ADMIN có thể xem tất cả lớp học, không cần kiểm tra quyền sở hữu
            boolean isAdmin = "ADMIN".equalsIgnoreCase(teacher.getRole());
            
            // Kiểm tra giáo viên có phải là chủ lớp không (trừ ADMIN)
            if (!isAdmin) {
                if (classroom.getTeacher() == null) {
                    System.out.println("getClassroomStatistics - Forbidden: Classroom teacher is NULL. Classroom ID: " + classId + ", Current teacher: " + teacher.getId());
                    return ResponseEntity.status(HttpStatus.FORBIDDEN)
                            .body("Lớp học này chưa được gán giáo viên. Vui lòng liên hệ quản trị viên để được hỗ trợ.");
                }
                
                if (!classroom.getTeacher().getId().equals(teacher.getId())) {
                    System.out.println("getClassroomStatistics - Forbidden: Teacher ID mismatch. Classroom teacher: " + 
                        classroom.getTeacher().getId() + " (" + classroom.getTeacher().getUsername() + ")" +
                        ", Current teacher: " + teacher.getId() + " (" + teacher.getUsername() + ")");
                    return ResponseEntity.status(HttpStatus.FORBIDDEN)
                            .body("Bạn không có quyền xem thống kê của lớp học này. Lớp học này thuộc về giáo viên: " + 
                                  (classroom.getTeacher().getFullName() != null ? classroom.getTeacher().getFullName() : classroom.getTeacher().getUsername()));
                }
            }

            // Lấy tất cả thành viên của lớp
            List<ClassMember> members = classMemberRepository.findByClassroom(classroom);
            List<Account> students = members.stream()
                    .filter(m -> m.getAccount() != null && "USER".equalsIgnoreCase(m.getAccount().getRole()))
                    .map(ClassMember::getAccount)
                    .collect(Collectors.toList());

            // Tính toán thống kê
            ClassStatisticsDTO stats = new ClassStatisticsDTO();
            stats.setClassId(classroom.getId());
            stats.setClassName(classroom.getClassName());
            stats.setClassCode(classroom.getClassCode());
            stats.setTotalStudents(students.size());

            // Tính tổng số bài học và bài kiểm tra đã hoàn thành
            int totalLessonsCompleted = 0;
            int totalTestsCompleted = 0;
            double totalScore = 0.0;
            int scoreCount = 0;

            List<ClassStatisticsDTO.StudentStatisticsDTO> studentStatsList = new java.util.ArrayList<>();

            for (Account student : students) {
                // Lấy progress của học sinh
                List<LessonProgress> lessonProgresses = lessonProgressRepository.findAllByAccount(student);
                List<TestProgress> testProgresses = testProgressRepository.findAllByAccount(student);

                int lessonsCompleted = (int) lessonProgresses.stream()
                        .filter(LessonProgress::isCompleted)
                        .count();
                int testsCompleted = testProgresses.size();

                totalLessonsCompleted += lessonsCompleted;
                totalTestsCompleted += testsCompleted;

                // Tính điểm trung bình từ test progress
                if (!testProgresses.isEmpty()) {
                    double avgScore = testProgresses.stream()
                            .mapToInt(TestProgress::getScore)
                            .average()
                            .orElse(0.0);
                    totalScore += avgScore;
                    scoreCount++;
                }

                // Tạo StudentStatisticsDTO
                ClassStatisticsDTO.StudentStatisticsDTO studentStats = new ClassStatisticsDTO.StudentStatisticsDTO();
                studentStats.setAccountId(student.getId());
                studentStats.setUsername(student.getUsername());
                studentStats.setFullName(student.getFullName());
                studentStats.setLessonsCompleted(lessonsCompleted);
                studentStats.setTestsCompleted(testsCompleted);
                studentStats.setEloRating(student.getEloRating() != null ? student.getEloRating() : 1500);

                if (!testProgresses.isEmpty()) {
                    double studentAvgScore = testProgresses.stream()
                            .mapToInt(TestProgress::getScore)
                            .average()
                            .orElse(0.0);
                    studentStats.setAverageScore(Math.round(studentAvgScore * 100.0) / 100.0);
                } else {
                    studentStats.setAverageScore(0.0);
                }

                studentStatsList.add(studentStats);
            }

            stats.setTotalLessonsCompleted(totalLessonsCompleted);
            stats.setTotalTestsCompleted(totalTestsCompleted);
            stats.setAverageScore(scoreCount > 0 ? Math.round((totalScore / scoreCount) * 100.0) / 100.0 : 0.0);
            stats.setStudents(studentStatsList);

            return ResponseEntity.ok(stats);
        } catch (ClassNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error: " + e.getMessage());
        }
    }

    /**
     * Lấy danh sách các thành viên (role USER) trong lớp học
     */
    @GetMapping("/teacher/classes/{classId}/members")
    @PreAuthorize("hasRole('TEACHER') or hasRole('ADMIN')")
    public ResponseEntity<?> getClassMembers(@PathVariable Long classId) {
        try {
            Account teacher = SecurityUtils.getAuthenticatedAccount();
            Classroom classroom = classroomRepository.findById(classId)
                    .orElseThrow(() -> new ClassNotFoundException("Class not found with id: " + classId));

            // ADMIN có thể xem tất cả lớp học, không cần kiểm tra quyền sở hữu
            boolean isAdmin = "ADMIN".equalsIgnoreCase(teacher.getRole());
            
            // Kiểm tra giáo viên có phải là chủ lớp không (trừ ADMIN)
            if (!isAdmin) {
                if (classroom.getTeacher() == null) {
                    System.out.println("getClassMembers - Forbidden: Classroom teacher is NULL. Classroom ID: " + classId + ", Current teacher: " + teacher.getId());
                    return ResponseEntity.status(HttpStatus.FORBIDDEN)
                            .body("Lớp học này chưa được gán giáo viên. Vui lòng liên hệ quản trị viên để được hỗ trợ.");
                }
                
                if (!classroom.getTeacher().getId().equals(teacher.getId())) {
                    System.out.println("getClassMembers - Forbidden: Teacher ID mismatch. Classroom teacher: " + 
                        classroom.getTeacher().getId() + " (" + classroom.getTeacher().getUsername() + ")" +
                        ", Current teacher: " + teacher.getId() + " (" + teacher.getUsername() + ")");
                    return ResponseEntity.status(HttpStatus.FORBIDDEN)
                            .body("Bạn không có quyền xem thành viên của lớp học này. Lớp học này thuộc về giáo viên: " + 
                                  (classroom.getTeacher().getFullName() != null ? classroom.getTeacher().getFullName() : classroom.getTeacher().getUsername()));
                }
            }

            List<ClassMember> members = classMemberRepository.findByClassroom(classroom);
            List<ClassMemberDTO> dtos = members.stream()
                    .filter(m -> m.getAccount() != null && "USER".equalsIgnoreCase(m.getAccount().getRole()))
                    .map(this::convertMemberToDTO)
                    .collect(Collectors.toList());

            return ResponseEntity.ok(dtos);
        } catch (ClassNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error: " + e.getMessage());
        }
    }

    /**
     * Loại bỏ học sinh khỏi lớp học - Chỉ cho phép TEACHER (chủ lớp) hoặc ADMIN
     */
    @DeleteMapping("/classes/{classId}/members/{accountId}")
    @PreAuthorize("hasRole('TEACHER') or hasRole('ADMIN')")
    public ResponseEntity<?> removeMember(@PathVariable Long classId, @PathVariable Long accountId) {
        try {
            Account teacher = SecurityUtils.getAuthenticatedAccount();
            Classroom classroom = classroomRepository.findById(classId)
                    .orElseThrow(() -> new ClassNotFoundException("Class not found with id: " + classId));

            // ADMIN có thể xóa thành viên khỏi bất kỳ lớp nào
            boolean isAdmin = "ADMIN".equalsIgnoreCase(teacher.getRole());
            
            // Kiểm tra giáo viên có phải là chủ lớp không (trừ ADMIN)
            if (!isAdmin) {
                if (classroom.getTeacher() == null || !classroom.getTeacher().getId().equals(teacher.getId())) {
                    return ResponseEntity.status(HttpStatus.FORBIDDEN)
                            .body("Bạn không có quyền loại bỏ thành viên khỏi lớp học này");
                }
            }

            // Tìm bản ghi ClassMember
            ClassMember memberToRemove = classMemberRepository.findByClassroom(classroom).stream()
                    .filter(m -> m.getAccount() != null && m.getAccount().getId().equals(accountId))
                    .findFirst()
                    .orElseThrow(() -> new RuntimeException("Học sinh không tồn tại trong lớp học này"));

            // Không cho phép xóa giáo viên (chủ lớp)
            if (memberToRemove.getAccount().getRole() != null && 
                ("TEACHER".equalsIgnoreCase(memberToRemove.getAccount().getRole()) || 
                 "ADMIN".equalsIgnoreCase(memberToRemove.getAccount().getRole()))) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body("Không thể loại bỏ giáo viên hoặc quản trị viên khỏi lớp học");
            }

            // Xóa bản ghi
            classMemberRepository.delete(memberToRemove);
            
            return ResponseEntity.ok("Đã loại bỏ học sinh khỏi lớp học thành công");
        } catch (ClassNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Error: " + e.getMessage());
        }
    }

    /**
     * Lấy nội dung bài học và bài kiểm tra riêng tư của lớp học
     */
    @GetMapping("/classes/{classId}/content")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<?> getClassroomContent(@PathVariable Long classId) {
        try {
            Account user = SecurityUtils.getAuthenticatedAccount();
            Classroom classroom = classroomRepository.findById(classId)
                    .orElseThrow(() -> new ClassNotFoundException("Class not found with id: " + classId));

            // Kiểm tra user có phải là thành viên của lớp không
            boolean isMember = classMemberRepository.findByClassroom(classroom).stream()
                    .anyMatch(m -> m.getAccount().getId().equals(user.getId()));
            
            if (!isMember) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body("Bạn không phải là thành viên của lớp học này");
            }

            // Lấy bài học và bài kiểm tra riêng tư của giáo viên
            Long teacherId = classroom.getTeacher().getId();
            
            // Sử dụng repository để lấy trực tiếp bài học riêng tư
            List<LessonSummaryDTO> lessons = lessonService.getAllLessons().stream()
                    .filter(l -> l.getIsPrivate() != null && l.getIsPrivate())
                    .filter(l -> {
                        // Kiểm tra xem bài học có thuộc về giáo viên của lớp không
                        // Bằng cách so sánh teacherName hoặc kiểm tra qua repository
                        return l.getTeacherName() != null && 
                               l.getTeacherName().equals(classroom.getTeacher().getFullName());
                    })
                    .collect(Collectors.toList());

            List<TestSummaryDTO> tests = testService.getAllTests().stream()
                    .filter(t -> t.getIsPrivate() != null && t.getIsPrivate())
                    .filter(t -> {
                        return t.getTeacherName() != null &&
                               t.getTeacherName().equals(classroom.getTeacher().getFullName());
                    })
                    .collect(Collectors.toList());

            Map<String, Object> response = new HashMap<>();
            response.put("lessons", lessons);
            response.put("tests", tests);

            return ResponseEntity.ok(response);
        } catch (ClassNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error: " + e.getMessage());
        }
    }

    /**
     * Lấy bảng xếp hạng nội bộ của lớp học với đầy đủ thông tin XP và ELO
     * Hỗ trợ sort theo XP hoặc ELO (mặc định là ELO)
     */
    @GetMapping("/classes/{classId}/leaderboard")
    @PreAuthorize("hasRole('USER') or hasRole('TEACHER') or hasRole('ADMIN')")
    public ResponseEntity<?> getClassroomLeaderboard(
            @PathVariable Long classId,
            @RequestParam(required = false, defaultValue = "elo") String sortBy,
            @RequestParam(required = false, defaultValue = "10") Integer limit) {
        try {
            Account user = SecurityUtils.getAuthenticatedAccount();
            Classroom classroom = classroomRepository.findById(classId)
                    .orElseThrow(() -> new ClassNotFoundException("Class not found with id: " + classId));

            // Kiểm tra quyền: TEACHER/ADMIN hoặc thành viên của lớp
            boolean isTeacher = "TEACHER".equalsIgnoreCase(user.getRole()) || "ADMIN".equalsIgnoreCase(user.getRole());
            boolean isMember = classMemberRepository.findByClassroom(classroom).stream()
                    .anyMatch(m -> m.getAccount().getId().equals(user.getId()));
            
            // TEACHER/ADMIN có thể xem leaderboard của lớp mình, USER chỉ xem được lớp mình tham gia
            if (!isTeacher && !isMember) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body("Bạn không phải là thành viên của lớp học này");
            }

            // Lấy tất cả thành viên và tính XP cho mỗi người
            List<ClassroomLeaderboardDTO> leaderboard = classMemberRepository.findByClassroom(classroom).stream()
                    .filter(m -> m.getAccount() != null && "USER".equalsIgnoreCase(m.getAccount().getRole()))
                    .map(member -> convertToLeaderboardDTO(member))
                    .collect(Collectors.toList());

            // Sắp xếp theo tiêu chí được chọn
            if ("xp".equalsIgnoreCase(sortBy)) {
                leaderboard.sort((a, b) -> Long.compare(
                    b.getTotalXp() != null ? b.getTotalXp() : 0L,
                    a.getTotalXp() != null ? a.getTotalXp() : 0L
                ));
            } else {
                // Mặc định sort theo ELO
                leaderboard.sort((a, b) -> Integer.compare(
                    b.getEloRating() != null ? b.getEloRating() : 1500,
                    a.getEloRating() != null ? a.getEloRating() : 1500
                ));
            }

            // Giới hạn số lượng
            if (limit != null && limit > 0) {
                leaderboard = leaderboard.stream().limit(limit).collect(Collectors.toList());
            }

            return ResponseEntity.ok(leaderboard);
        } catch (ClassNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error: " + e.getMessage());
        }
    }

    /**
     * Chuyển đổi Classroom entity sang DTO
     */
    private ClassroomDTO convertToDTO(Classroom classroom) {
        ClassroomDTO dto = new ClassroomDTO();
        dto.setId(classroom.getId());
        dto.setClassName(classroom.getClassName());
        dto.setClassCode(classroom.getClassCode());
        if (classroom.getTeacher() != null) {
            dto.setTeacherId(classroom.getTeacher().getId());
            dto.setTeacherFullName(classroom.getTeacher().getFullName());
        }
        dto.setCreatedAt(classroom.getCreatedAt());
        dto.setAnnouncement(classroom.getAnnouncement());

        // Đếm số thành viên
        List<ClassMember> members = classMemberRepository.findByClassroom(classroom);
        dto.setMemberCount(members.size());

        return dto;
    }

    /**
     * Chuyển đổi ClassMember entity sang DTO
     */
    private ClassMemberDTO convertMemberToDTO(ClassMember member) {
        ClassMemberDTO dto = new ClassMemberDTO();
        if (member.getAccount() != null) {
            dto.setAccountId(member.getAccount().getId());
            dto.setFullName(member.getAccount().getFullName());
            dto.setUsername(member.getAccount().getUsername());
            dto.setEloRating(member.getAccount().getEloRating());
        }
        dto.setJoinedAt(member.getJoinedAt());
        return dto;
    }

    /**
     * Chuyển đổi ClassMember entity sang ClassroomLeaderboardDTO với đầy đủ thông tin XP và ELO
     */
    private ClassroomLeaderboardDTO convertToLeaderboardDTO(ClassMember member) {
        ClassroomLeaderboardDTO dto = new ClassroomLeaderboardDTO();
        if (member.getAccount() == null) {
            return dto;
        }

        Account account = member.getAccount();
        dto.setAccountId(account.getId());
        dto.setFullName(account.getFullName());
        dto.setUsername(account.getUsername());
        dto.setJoinedAt(member.getJoinedAt());
        dto.setEloRating(account.getEloRating() != null ? account.getEloRating() : 1500);

        // Lấy progress và tính XP
        List<LessonProgress> lessonProgresses = lessonProgressRepository.findAllByAccount(account);
        List<TestProgress> testProgresses = testProgressRepository.findAllByAccount(account);

        int completedLessons = (int) lessonProgresses.stream()
                .filter(LessonProgress::isCompleted)
                .count();
        int completedTests = testProgresses.size();

        double averageTestScore = testProgresses.isEmpty() ? 0.0 : testProgresses.stream()
                .mapToInt(TestProgress::getScore)
                .average()
                .orElse(0.0);

        // Tính XP theo công thức thống nhất
        long totalXp = completedLessons * 120L + Math.round(averageTestScore * 4);
        int currentLevel = (int) (totalXp / 1000) + 1;

        // Tính streak (từ cả lesson và test)
        long lessonTimeSpent = lessonProgresses.stream()
                .map(LessonProgress::getTimeSpentSeconds)
                .filter(java.util.Objects::nonNull)
                .mapToLong(Integer::longValue)
                .sum();
        long testTimeSpent = testProgresses.stream()
                .map(TestProgress::getTimeSpentSeconds)
                .filter(java.util.Objects::nonNull)
                .mapToLong(Integer::longValue)
                .sum();

        // Tính streak sử dụng UserProgressService
        com.ptit.englishlearningsuite.dto.UserProgressSummaryDTO progressSummary = 
                userProgressService.getProgressSummary(account.getId());
        int currentStreak = progressSummary.getCurrentStreak();
        int longestStreak = progressSummary.getLongestStreak();

        dto.setTotalXp(totalXp);
        dto.setCurrentLevel(currentLevel);
        dto.setCompletedLessons(completedLessons);
        dto.setCompletedTests(completedTests);
        dto.setAverageTestScore(Math.round(averageTestScore * 100.0) / 100.0);
        dto.setCurrentStreak(currentStreak);
        dto.setLongestStreak(longestStreak);
        dto.setLessonTimeSpentSeconds(lessonTimeSpent);
        dto.setTestTimeSpentSeconds(testTimeSpent);

        return dto;
    }

    /**
     * Lấy danh sách bài học và bài kiểm tra của teacher trong lớp học
     */
    @GetMapping("/teacher/classes/{classId}/content")
    @PreAuthorize("hasRole('TEACHER') or hasRole('ADMIN')")
    public ResponseEntity<?> getTeacherClassroomContent(@PathVariable Long classId) {
        System.out.println("=== getTeacherClassroomContent called with classId: " + classId + " ===");
        try {
            Account teacher = SecurityUtils.getAuthenticatedAccount();
            System.out.println("getTeacherClassroomContent - Teacher: " + teacher.getUsername() + " (ID: " + teacher.getId() + ")");
            Classroom classroom = classroomRepository.findById(classId)
                    .orElseThrow(() -> new ClassNotFoundException("Class not found with id: " + classId));
            System.out.println("getTeacherClassroomContent - Classroom: " + classroom.getClassName() + " (ID: " + classroom.getId() + ")");

            // ADMIN có thể xem tất cả lớp học
            boolean isAdmin = "ADMIN".equalsIgnoreCase(teacher.getRole());
            
            // Kiểm tra giáo viên có phải là chủ lớp không (trừ ADMIN)
            if (!isAdmin) {
                if (classroom.getTeacher() == null || !classroom.getTeacher().getId().equals(teacher.getId())) {
                    return ResponseEntity.status(HttpStatus.FORBIDDEN)
                            .body("Bạn không có quyền xem nội dung của lớp học này");
                }
            }

            // Sử dụng teacherId từ authenticated account (teacher đang đăng nhập)
            // Thay vì teacherId của classroom để đảm bảo lấy đúng bài học/bài kiểm tra của teacher hiện tại
            Long authenticatedTeacherId = teacher.getId();
            
            System.out.println("getTeacherClassroomContent - Authenticated Teacher ID: " + authenticatedTeacherId);
            System.out.println("getTeacherClassroomContent - Classroom Teacher ID: " + (classroom.getTeacher() != null ? classroom.getTeacher().getId() : "NULL"));
            
            // Lấy bài học và bài kiểm tra của lớp học này (lọc theo classroom_id)
            List<com.ptit.englishlearningsuite.entity.Lesson> teacherLessonsEntities = 
                    lessonRepository.findAllLessonsByTeacher(authenticatedTeacherId);
            List<com.ptit.englishlearningsuite.entity.Test> teacherTestsEntities = 
                    testRepository.findAllTestsByTeacher(authenticatedTeacherId);
            
            // Lọc chỉ lấy bài học/bài kiểm tra thuộc về lớp học này (classroom_id = classId)
            // và là private (để hiển thị trong lớp học)
            teacherLessonsEntities = teacherLessonsEntities.stream()
                    .filter(l -> l.getIsPrivate() != null && l.getIsPrivate())
                    .filter(l -> l.getClassroom() != null && l.getClassroom().getId().equals(classId))
                    .collect(Collectors.toList());
            teacherTestsEntities = teacherTestsEntities.stream()
                    .filter(t -> t.getIsPrivate() != null && t.getIsPrivate())
                    .filter(t -> t.getClassroom() != null && t.getClassroom().getId().equals(classId))
                    .collect(Collectors.toList());
            
            System.out.println("getTeacherClassroomContent - Found " + teacherLessonsEntities.size() + " lessons");
            System.out.println("getTeacherClassroomContent - Found " + teacherTestsEntities.size() + " tests");
            
            // Debug: In ra thông tin các bài học/bài kiểm tra
            for (com.ptit.englishlearningsuite.entity.Lesson lesson : teacherLessonsEntities) {
                System.out.println("Lesson: ID=" + lesson.getId() + ", Name=" + lesson.getName() + 
                    ", isPrivate=" + lesson.getIsPrivate() + 
                    ", Teacher=" + (lesson.getTeacher() != null ? lesson.getTeacher().getId() : "NULL"));
            }
            for (com.ptit.englishlearningsuite.entity.Test test : teacherTestsEntities) {
                System.out.println("Test: ID=" + test.getId() + ", Name=" + test.getName() + 
                    ", isPrivate=" + test.getIsPrivate() + 
                    ", Teacher=" + (test.getTeacher() != null ? test.getTeacher().getId() : "NULL"));
            }
            
            // Convert sang DTO
            List<LessonSummaryDTO> teacherLessons = teacherLessonsEntities.stream()
                    .map(lesson -> {
                        LessonSummaryDTO dto = new LessonSummaryDTO();
                        dto.setId(lesson.getId());
                        dto.setLessonNumber(lesson.getLessonNumber());
                        dto.setLevel(lesson.getLevel());
                        dto.setName(lesson.getName());
                        dto.setIsPrivate(lesson.getIsPrivate());
                        if (lesson.getTeacher() != null) {
                            dto.setTeacherName(lesson.getTeacher().getFullName());
                        }
                        return dto;
                    })
                    .collect(Collectors.toList());

            List<TestSummaryDTO> teacherTests = teacherTestsEntities.stream()
                    .map(test -> {
                        TestSummaryDTO dto = new TestSummaryDTO();
                        dto.setId(test.getId());
                        dto.setName(test.getName());
                        dto.setLevel(test.getLevel());
                        dto.setIsPrivate(test.getIsPrivate());
                        if (test.getTeacher() != null) {
                            dto.setTeacherName(test.getTeacher().getFullName());
                        }
                        return dto;
                    })
                    .collect(Collectors.toList());

            Map<String, Object> response = new HashMap<>();
            response.put("lessons", teacherLessons);
            response.put("tests", teacherTests);

            System.out.println("getTeacherClassroomContent - Returning response with " + teacherLessons.size() + " lessons and " + teacherTests.size() + " tests");
            return ResponseEntity.ok(response);
        } catch (ClassNotFoundException e) {
            System.out.println("getTeacherClassroomContent - ClassNotFoundException: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        } catch (Exception e) {
            System.out.println("getTeacherClassroomContent - Exception: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error: " + e.getMessage());
        }
    }

    /**
     * Lấy chi tiết progress của học sinh cho một bài học cụ thể
     */
    @GetMapping("/teacher/classes/{classId}/lessons/{lessonId}/progress")
    @PreAuthorize("hasRole('TEACHER') or hasRole('ADMIN')")
    public ResponseEntity<?> getLessonProgress(@PathVariable Long classId, @PathVariable Long lessonId) {
        try {
            Account teacher = SecurityUtils.getAuthenticatedAccount();
            Classroom classroom = classroomRepository.findById(classId)
                    .orElseThrow(() -> new ClassNotFoundException("Class not found"));

            boolean isAdmin = "ADMIN".equalsIgnoreCase(teacher.getRole());
            if (!isAdmin && (classroom.getTeacher() == null || !classroom.getTeacher().getId().equals(teacher.getId()))) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body("Bạn không có quyền xem progress của lớp học này");
            }

            Lesson lesson = lessonRepository.findById(lessonId)
                    .orElseThrow(() -> new RuntimeException("Lesson not found"));

            // Lấy tất cả progress của bài học này
            List<LessonProgress> progressList = lessonProgressRepository.findAllByLesson(lesson);

            // Lọc chỉ lấy progress của học sinh trong lớp
            List<Account> classStudents = classMemberRepository.findByClassroom(classroom).stream()
                    .map(ClassMember::getAccount)
                    .filter(acc -> "USER".equalsIgnoreCase(acc.getRole()))
                    .collect(Collectors.toList());

            List<Long> studentIds = classStudents.stream()
                    .map(Account::getId)
                    .collect(Collectors.toList());

            List<LessonProgressDetailDTO> progressDetails = progressList.stream()
                    .filter(p -> studentIds.contains(p.getAccount().getId()))
                    .map(p -> {
                        LessonProgressDetailDTO dto = new LessonProgressDetailDTO();
                        dto.setId(p.getId());
                        dto.setAccountId(p.getAccount().getId());
                        dto.setUsername(p.getAccount().getUsername());
                        dto.setFullName(p.getAccount().getFullName());
                        dto.setLessonId(p.getLesson().getId());
                        dto.setLessonName(p.getLesson().getName());
                        dto.setScore(p.getScore());
                        dto.setCompleted(p.isCompleted());
                        dto.setTimeSpentSeconds(p.getTimeSpentSeconds());
                        dto.setCompletedAt(p.getCompletedAt());
                        dto.setEloRating(p.getAccount().getEloRating() != null ? p.getAccount().getEloRating() : 1500);
                        return dto;
                    })
                    .collect(Collectors.toList());

            return ResponseEntity.ok(progressDetails);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error: " + e.getMessage());
        }
    }

    /**
     * Lấy chi tiết progress của học sinh cho một bài kiểm tra cụ thể
     */
    @GetMapping("/teacher/classes/{classId}/tests/{testId}/progress")
    @PreAuthorize("hasRole('TEACHER') or hasRole('ADMIN')")
    public ResponseEntity<?> getTestProgress(@PathVariable Long classId, @PathVariable Long testId) {
        try {
            Account teacher = SecurityUtils.getAuthenticatedAccount();
            Classroom classroom = classroomRepository.findById(classId)
                    .orElseThrow(() -> new ClassNotFoundException("Class not found"));

            boolean isAdmin = "ADMIN".equalsIgnoreCase(teacher.getRole());
            if (!isAdmin && (classroom.getTeacher() == null || !classroom.getTeacher().getId().equals(teacher.getId()))) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body("Bạn không có quyền xem progress của lớp học này");
            }

            Test test = testRepository.findById(testId)
                    .orElseThrow(() -> new RuntimeException("Test not found"));

            // Lấy tất cả progress của bài kiểm tra này
            List<TestProgress> progressList = testProgressRepository.findAllByTest(test);

            // Lọc chỉ lấy progress của học sinh trong lớp
            List<Account> classStudents = classMemberRepository.findByClassroom(classroom).stream()
                    .map(ClassMember::getAccount)
                    .filter(acc -> "USER".equalsIgnoreCase(acc.getRole()))
                    .collect(Collectors.toList());

            List<Long> studentIds = classStudents.stream()
                    .map(Account::getId)
                    .collect(Collectors.toList());

            List<TestProgressDetailDTO> progressDetails = progressList.stream()
                    .filter(p -> studentIds.contains(p.getAccount().getId()))
                    .map(p -> {
                        TestProgressDetailDTO dto = new TestProgressDetailDTO();
                        dto.setId(p.getId());
                        dto.setAccountId(p.getAccount().getId());
                        dto.setUsername(p.getAccount().getUsername());
                        dto.setFullName(p.getAccount().getFullName());
                        dto.setTestId(p.getTest().getId());
                        dto.setTestName(p.getTest().getName());
                        dto.setScore(p.getScore());
                        dto.setTimeSpentSeconds(p.getTimeSpentSeconds());
                        dto.setCompletedAt(p.getCompletedAt());
                        dto.setEloRating(p.getAccount().getEloRating() != null ? p.getAccount().getEloRating() : 1500);
                        return dto;
                    })
                    .collect(Collectors.toList());

            return ResponseEntity.ok(progressDetails);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error: " + e.getMessage());
        }
    }

    /**
     * Lấy thống kê phân nhóm học sinh và câu hỏi sai nhiều nhất
     */
    @GetMapping("/teacher/classes/{classId}/analytics")
    @PreAuthorize("hasRole('TEACHER') or hasRole('ADMIN')")
    public ResponseEntity<?> getClassroomAnalytics(@PathVariable Long classId) {
        try {
            Account teacher = SecurityUtils.getAuthenticatedAccount();
            Classroom classroom = classroomRepository.findById(classId)
                    .orElseThrow(() -> new ClassNotFoundException("Class not found"));

            boolean isAdmin = "ADMIN".equalsIgnoreCase(teacher.getRole());
            if (!isAdmin && (classroom.getTeacher() == null || !classroom.getTeacher().getId().equals(teacher.getId()))) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body("Bạn không có quyền xem analytics của lớp học này");
            }

            // Lấy danh sách học sinh trong lớp
            List<Account> students = classMemberRepository.findByClassroom(classroom).stream()
                    .map(ClassMember::getAccount)
                    .filter(acc -> "USER".equalsIgnoreCase(acc.getRole()))
                    .collect(Collectors.toList());

            // Phân nhóm học sinh dựa trên Elo rating
            // Nhóm khá: Elo >= 1600
            // Nhóm cần phụ đạo: Elo < 1400
            // Nhóm trung bình: 1400 <= Elo < 1600
            List<Map<String, Object>> advancedStudents = new java.util.ArrayList<>();
            List<Map<String, Object>> averageStudents = new java.util.ArrayList<>();
            List<Map<String, Object>> needSupportStudents = new java.util.ArrayList<>();

            for (Account student : students) {
                int elo = student.getEloRating() != null ? student.getEloRating() : 1500;
                Map<String, Object> studentInfo = new HashMap<>();
                studentInfo.put("accountId", student.getId());
                studentInfo.put("username", student.getUsername());
                studentInfo.put("fullName", student.getFullName());
                studentInfo.put("eloRating", elo);

                // Tính số bài học và bài kiểm tra đã hoàn thành
                List<LessonProgress> lessonProgresses = lessonProgressRepository.findAllByAccount(student);
                List<TestProgress> testProgresses = testProgressRepository.findAllByAccount(student);
                int lessonsCompleted = (int) lessonProgresses.stream()
                        .filter(LessonProgress::isCompleted)
                        .count();
                int testsCompleted = testProgresses.size();
                double avgScore = testProgresses.isEmpty() ? 0.0 :
                        testProgresses.stream().mapToInt(TestProgress::getScore).average().orElse(0.0);

                studentInfo.put("lessonsCompleted", lessonsCompleted);
                studentInfo.put("testsCompleted", testsCompleted);
                studentInfo.put("averageScore", avgScore);

                if (elo >= 1600) {
                    advancedStudents.add(studentInfo);
                } else if (elo < 1400) {
                    needSupportStudents.add(studentInfo);
                } else {
                    averageStudents.add(studentInfo);
                }
            }

            Map<String, Object> analytics = new HashMap<>();
            analytics.put("advancedStudents", advancedStudents);
            analytics.put("averageStudents", averageStudents);
            analytics.put("needSupportStudents", needSupportStudents);
            analytics.put("totalStudents", students.size());

            // Note: Thống kê câu hỏi sai nhiều nhất cần dữ liệu chi tiết từng câu trả lời
            // Hiện tại không có bảng lưu trữ chi tiết này, nên sẽ trả về empty list
            analytics.put("mostMissedQuestions", new java.util.ArrayList<>());

            return ResponseEntity.ok(analytics);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error: " + e.getMessage());
        }
    }
}

