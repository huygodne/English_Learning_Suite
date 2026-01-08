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

    @GetMapping("/teacher/classes/{classId}/statistics")
    @PreAuthorize("hasRole('TEACHER') or hasRole('ADMIN')")
    public ResponseEntity<?> getClassroomStatistics(@PathVariable Long classId) {
        try {
            Account teacher = SecurityUtils.getAuthenticatedAccount();
            
            System.out.println("getClassroomStatistics - Teacher ID: " + teacher.getId() + ", Role: " + teacher.getRole());
            
            Classroom classroom = classroomRepository.findById(classId)
                    .orElseThrow(() -> new ClassNotFoundException("Class not found with id: " + classId));

            boolean isAdmin = "ADMIN".equalsIgnoreCase(teacher.getRole());
            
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

            List<ClassMember> members = classMemberRepository.findByClassroom(classroom);
            List<Account> students = members.stream()
                    .filter(m -> m.getAccount() != null && "USER".equalsIgnoreCase(m.getAccount().getRole()))
                    .map(ClassMember::getAccount)
                    .collect(Collectors.toList());

            ClassStatisticsDTO stats = new ClassStatisticsDTO();
            stats.setClassId(classroom.getId());
            stats.setClassName(classroom.getClassName());
            stats.setClassCode(classroom.getClassCode());
            stats.setTotalStudents(students.size());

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

                if (!testProgresses.isEmpty()) {
                    double avgScore = testProgresses.stream()
                            .mapToInt(TestProgress::getScore)
                            .average()
                            .orElse(0.0);
                    totalScore += avgScore;
                    scoreCount++;
                }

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

    @GetMapping("/teacher/classes/{classId}/members")
    @PreAuthorize("hasRole('TEACHER') or hasRole('ADMIN')")
    public ResponseEntity<?> getClassMembers(@PathVariable Long classId) {
        try {
            Account teacher = SecurityUtils.getAuthenticatedAccount();
            Classroom classroom = classroomRepository.findById(classId)
                    .orElseThrow(() -> new ClassNotFoundException("Class not found with id: " + classId));

            boolean isAdmin = "ADMIN".equalsIgnoreCase(teacher.getRole());
            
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

    @DeleteMapping("/classes/{classId}/members/{accountId}")
    @PreAuthorize("hasRole('TEACHER') or hasRole('ADMIN')")
    public ResponseEntity<?> removeMember(@PathVariable Long classId, @PathVariable Long accountId) {
        try {
            Account teacher = SecurityUtils.getAuthenticatedAccount();
            Classroom classroom = classroomRepository.findById(classId)
                    .orElseThrow(() -> new ClassNotFoundException("Class not found with id: " + classId));

            boolean isAdmin = "ADMIN".equalsIgnoreCase(teacher.getRole());
            
            if (!isAdmin) {
                if (classroom.getTeacher() == null || !classroom.getTeacher().getId().equals(teacher.getId())) {
                    return ResponseEntity.status(HttpStatus.FORBIDDEN)
                            .body("Bạn không có quyền loại bỏ thành viên khỏi lớp học này");
                }
            }

            ClassMember memberToRemove = classMemberRepository.findByClassroom(classroom).stream()
                    .filter(m -> m.getAccount() != null && m.getAccount().getId().equals(accountId))
                    .findFirst()
                    .orElseThrow(() -> new RuntimeException("Học sinh không tồn tại trong lớp học này"));

            if (memberToRemove.getAccount().getRole() != null &&
                ("TEACHER".equalsIgnoreCase(memberToRemove.getAccount().getRole()) || 
                 "ADMIN".equalsIgnoreCase(memberToRemove.getAccount().getRole()))) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body("Không thể loại bỏ giáo viên hoặc quản trị viên khỏi lớp học");
            }

            classMemberRepository.delete(memberToRemove);
            
            return ResponseEntity.ok("Đã loại bỏ học sinh khỏi lớp học thành công");
        } catch (ClassNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Error: " + e.getMessage());
        }
    }

    @GetMapping("/classes/{classId}/content")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<?> getClassroomContent(
            @PathVariable Long classId,
            @RequestParam(required = false, defaultValue = "0") Integer lessonPage,
            @RequestParam(required = false, defaultValue = "10") Integer lessonSize,
            @RequestParam(required = false, defaultValue = "0") Integer testPage,
            @RequestParam(required = false, defaultValue = "10") Integer testSize) {
        try {
            Account user = SecurityUtils.getAuthenticatedAccount();
            Classroom classroom = classroomRepository.findById(classId)
                    .orElseThrow(() -> new ClassNotFoundException("Class not found with id: " + classId));

            boolean isMember = classMemberRepository.findByClassroom(classroom).stream()
                    .anyMatch(m -> m.getAccount().getId().equals(user.getId()));
            
            if (!isMember) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body("Bạn không phải là thành viên của lớp học này");
            }

            // Query lessons và tests trực tiếp theo classroom_id
            List<Lesson> allClassroomLessons = lessonRepository.findByClassroomId(classId);
            List<Test> allClassroomTests = testRepository.findByClassroomId(classId);
            
            // Pagination cho lessons
            int lessonTotal = allClassroomLessons.size();
            int lessonStart = lessonPage * lessonSize;
            int lessonEnd = Math.min(lessonStart + lessonSize, lessonTotal);
            List<Lesson> paginatedLessons = lessonStart < lessonTotal 
                    ? allClassroomLessons.subList(lessonStart, lessonEnd)
                    : new java.util.ArrayList<>();
            
            // Pagination cho tests
            int testTotal = allClassroomTests.size();
            int testStart = testPage * testSize;
            int testEnd = Math.min(testStart + testSize, testTotal);
            List<Test> paginatedTests = testStart < testTotal 
                    ? allClassroomTests.subList(testStart, testEnd)
                    : new java.util.ArrayList<>();
            
            // Convert sang DTO
            List<LessonSummaryDTO> lessons = paginatedLessons.stream()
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

            List<TestSummaryDTO> tests = paginatedTests.stream()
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
            response.put("lessons", lessons);
            response.put("tests", tests);
            response.put("lessonTotal", lessonTotal);
            response.put("lessonPage", lessonPage);
            response.put("lessonSize", lessonSize);
            response.put("lessonTotalPages", (int) Math.ceil((double) lessonTotal / lessonSize));
            response.put("testTotal", testTotal);
            response.put("testPage", testPage);
            response.put("testSize", testSize);
            response.put("testTotalPages", (int) Math.ceil((double) testTotal / testSize));

            return ResponseEntity.ok(response);
        } catch (ClassNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error: " + e.getMessage());
        }
    }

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

            boolean isTeacher = "TEACHER".equalsIgnoreCase(user.getRole()) || "ADMIN".equalsIgnoreCase(user.getRole());
            boolean isMember = classMemberRepository.findByClassroom(classroom).stream()
                    .anyMatch(m -> m.getAccount().getId().equals(user.getId()));
            
            if (!isTeacher && !isMember) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body("Bạn không phải là thành viên của lớp học này");
            }

            List<ClassroomLeaderboardDTO> leaderboard = classMemberRepository.findByClassroom(classroom).stream()
                    .filter(m -> m.getAccount() != null && "USER".equalsIgnoreCase(m.getAccount().getRole()))
                    .map(member -> convertToLeaderboardDTO(member))
                    .collect(Collectors.toList());

            if ("xp".equalsIgnoreCase(sortBy)) {
                leaderboard.sort((a, b) -> Long.compare(
                    b.getTotalXp() != null ? b.getTotalXp() : 0L,
                    a.getTotalXp() != null ? a.getTotalXp() : 0L
                ));
            } else {
                leaderboard.sort((a, b) -> Integer.compare(
                    b.getEloRating() != null ? b.getEloRating() : 1500,
                    a.getEloRating() != null ? a.getEloRating() : 1500
                ));
            }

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

        List<ClassMember> members = classMemberRepository.findByClassroom(classroom);
        dto.setMemberCount(members.size());

        return dto;
    }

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

        long totalXp = completedLessons * 120L + Math.round(averageTestScore * 4);
        int currentLevel = (int) (totalXp / 1000) + 1;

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

    @GetMapping("/teacher/classes/{classId}/content")
    @PreAuthorize("hasRole('TEACHER') or hasRole('ADMIN')")
    public ResponseEntity<?> getTeacherClassroomContent(
            @PathVariable Long classId,
            @RequestParam(required = false, defaultValue = "0") Integer lessonPage,
            @RequestParam(required = false, defaultValue = "10") Integer lessonSize,
            @RequestParam(required = false, defaultValue = "0") Integer testPage,
            @RequestParam(required = false, defaultValue = "10") Integer testSize) {
        System.out.println("=== getTeacherClassroomContent called with classId: " + classId + " ===");
        try {
            Account teacher = SecurityUtils.getAuthenticatedAccount();
            System.out.println("getTeacherClassroomContent - Teacher: " + teacher.getUsername() + " (ID: " + teacher.getId() + ")");
            Classroom classroom = classroomRepository.findById(classId)
                    .orElseThrow(() -> new ClassNotFoundException("Class not found with id: " + classId));
            System.out.println("getTeacherClassroomContent - Classroom: " + classroom.getClassName() + " (ID: " + classroom.getId() + ")");

            boolean isAdmin = "ADMIN".equalsIgnoreCase(teacher.getRole());
            
            if (!isAdmin) {
                if (classroom.getTeacher() == null || !classroom.getTeacher().getId().equals(teacher.getId())) {
                    return ResponseEntity.status(HttpStatus.FORBIDDEN)
                            .body("Bạn không có quyền xem nội dung của lớp học này");
                }
            }

            Long authenticatedTeacherId = teacher.getId();
            
            System.out.println("getTeacherClassroomContent - Authenticated Teacher ID: " + authenticatedTeacherId);
            System.out.println("getTeacherClassroomContent - Classroom Teacher ID: " + (classroom.getTeacher() != null ? classroom.getTeacher().getId() : "NULL"));
            
            List<com.ptit.englishlearningsuite.entity.Lesson> allTeacherLessonsEntities =
                    lessonRepository.findAllLessonsByTeacher(authenticatedTeacherId);
            List<com.ptit.englishlearningsuite.entity.Test> allTeacherTestsEntities = 
                    testRepository.findAllTestsByTeacher(authenticatedTeacherId);
            
            allTeacherLessonsEntities = allTeacherLessonsEntities.stream()
                    .filter(l -> l.getIsPrivate() != null && l.getIsPrivate())
                    .filter(l -> l.getClassroom() != null && l.getClassroom().getId().equals(classId))
                    .collect(Collectors.toList());
            allTeacherTestsEntities = allTeacherTestsEntities.stream()
                    .filter(t -> t.getIsPrivate() != null && t.getIsPrivate())
                    .filter(t -> t.getClassroom() != null && t.getClassroom().getId().equals(classId))
                    .collect(Collectors.toList());
            
            System.out.println("getTeacherClassroomContent - Found " + allTeacherLessonsEntities.size() + " lessons");
            System.out.println("getTeacherClassroomContent - Found " + allTeacherTestsEntities.size() + " tests");
            
            // Pagination cho lessons
            int lessonTotal = allTeacherLessonsEntities.size();
            int lessonStart = lessonPage * lessonSize;
            int lessonEnd = Math.min(lessonStart + lessonSize, lessonTotal);
            List<com.ptit.englishlearningsuite.entity.Lesson> teacherLessonsEntities = lessonStart < lessonTotal 
                    ? allTeacherLessonsEntities.subList(lessonStart, lessonEnd)
                    : new java.util.ArrayList<>();
            
            // Pagination cho tests
            int testTotal = allTeacherTestsEntities.size();
            int testStart = testPage * testSize;
            int testEnd = Math.min(testStart + testSize, testTotal);
            List<com.ptit.englishlearningsuite.entity.Test> teacherTestsEntities = testStart < testTotal 
                    ? allTeacherTestsEntities.subList(testStart, testEnd)
                    : new java.util.ArrayList<>();
            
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
            response.put("lessonTotal", lessonTotal);
            response.put("lessonPage", lessonPage);
            response.put("lessonSize", lessonSize);
            response.put("lessonTotalPages", (int) Math.ceil((double) lessonTotal / lessonSize));
            response.put("testTotal", testTotal);
            response.put("testPage", testPage);
            response.put("testSize", testSize);
            response.put("testTotalPages", (int) Math.ceil((double) testTotal / testSize));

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

            List<LessonProgress> progressList = lessonProgressRepository.findAllByLesson(lesson);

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

            List<TestProgress> progressList = testProgressRepository.findAllByTest(test);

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

            List<Account> students = classMemberRepository.findByClassroom(classroom).stream()
                    .map(ClassMember::getAccount)
                    .filter(acc -> "USER".equalsIgnoreCase(acc.getRole()))
                    .collect(Collectors.toList());

            List<Map<String, Object>> advancedStudents = new java.util.ArrayList<>();
            List<Map<String, Object>> averageStudents = new java.util.ArrayList<>();
            List<Map<String, Object>> needSupportStudents = new java.util.ArrayList<>();

            for (Account student : students) {
                int elo = student.getEloRating() != null ? student.getEloRating() : 0;
                Map<String, Object> studentInfo = new HashMap<>();
                studentInfo.put("accountId", student.getId());
                studentInfo.put("username", student.getUsername());
                studentInfo.put("fullName", student.getFullName());
                studentInfo.put("eloRating", elo);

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

                if (elo >= 1400) {
                    advancedStudents.add(studentInfo);
                } else if (elo < 1150) {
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

            analytics.put("mostMissedQuestions", new java.util.ArrayList<>());

            return ResponseEntity.ok(analytics);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error: " + e.getMessage());
        }
    }

    @PutMapping("/teacher/classes/{classId}/announcement")
    @PreAuthorize("hasRole('TEACHER') or hasRole('ADMIN')")
    public ResponseEntity<?> updateAnnouncement(
            @PathVariable Long classId,
            @RequestBody Map<String, String> request) {
        try {
            Account teacher = SecurityUtils.getAuthenticatedAccount();
            Classroom classroom = classroomRepository.findById(classId)
                    .orElseThrow(() -> new ClassNotFoundException("Class not found"));

            boolean isAdmin = "ADMIN".equalsIgnoreCase(teacher.getRole());
            if (!isAdmin && (classroom.getTeacher() == null || !classroom.getTeacher().getId().equals(teacher.getId()))) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body("Bạn không có quyền cập nhật thông báo của lớp học này");
            }

            String announcement = request.get("announcement");
            classroom.setAnnouncement(announcement);
            classroomRepository.save(classroom);

            ClassroomDTO dto = convertToDTO(classroom);
            return ResponseEntity.ok(dto);
        } catch (ClassNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error: " + e.getMessage());
        }
    }
}

