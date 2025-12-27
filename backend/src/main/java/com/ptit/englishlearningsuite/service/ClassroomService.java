package com.ptit.englishlearningsuite.service;

import com.ptit.englishlearningsuite.entity.Account;
import com.ptit.englishlearningsuite.entity.ClassMember;
import com.ptit.englishlearningsuite.entity.Classroom;
import com.ptit.englishlearningsuite.exception.ClassAlreadyJoinedException;
import com.ptit.englishlearningsuite.exception.ClassNotFoundException;
import com.ptit.englishlearningsuite.exception.UnauthorizedRoleException;
import com.ptit.englishlearningsuite.repository.AccountRepository;
import com.ptit.englishlearningsuite.repository.ClassMemberRepository;
import com.ptit.englishlearningsuite.repository.ClassroomRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Random;

@Service
public class ClassroomService {

    @Autowired
    private ClassroomRepository classroomRepository;

    @Autowired
    private ClassMemberRepository classMemberRepository;

    @Autowired
    private AccountRepository accountRepository;

    private static final String CHARACTERS = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
    private static final int CODE_LENGTH = 6;
    private final Random random = new Random();

    /**
     * Sinh mã lớp học duy nhất (6 ký tự: chữ cái in hoa và số)
     * Kiểm tra trong DB, nếu trùng thì tạo lại cho đến khi duy nhất
     */
    private String generateUniqueClassCode() {
        String classCode;
        int attempts = 0;
        do {
            classCode = generateClassCode();
            attempts++;
            if (attempts > 100) {
                throw new RuntimeException("Failed to generate unique class code after 100 attempts");
            }
        } while (classroomRepository.findByClassCode(classCode).isPresent());
        return classCode;
    }

    /**
     * Tạo lớp học mới
     * @param name Tên lớp học
     * @param teacher Giáo viên tạo lớp (phải có role TEACHER)
     * @return Lớp học đã được tạo
     * @throws UnauthorizedRoleException nếu teacher không có role TEACHER
     */
    @Transactional
    public Classroom createClass(String name, Account teacher) {
        // Kiểm tra role của giáo viên
        String role = teacher.getRole() != null ? teacher.getRole().toUpperCase().trim() : "USER";
        if (!"TEACHER".equals(role) && !"ADMIN".equals(role)) {
            throw new UnauthorizedRoleException("Only teachers can create classes. Current role: " + role);
        }

        // Tạo mã lớp học duy nhất
        String classCode = generateUniqueClassCode();

        // Tạo lớp học mới
        Classroom classroom = new Classroom();
        classroom.setClassName(name);
        classroom.setClassCode(classCode);
        classroom.setTeacher(teacher);

        return classroomRepository.save(classroom);
    }

    /**
     * Tham gia lớp học bằng mã lớp
     * @param code Mã lớp học (6 ký tự)
     * @param user Người dùng muốn tham gia (thường có role USER)
     * @return Lớp học đã tham gia
     * @throws ClassNotFoundException nếu không tìm thấy lớp với mã code
     * @throws ClassAlreadyJoinedException nếu người dùng đã tham gia lớp này
     */
    @Transactional
    public Classroom joinClass(String code, Account user) {
        // Tìm lớp học theo mã
        Classroom classroom = classroomRepository.findByClassCode(code)
                .orElseThrow(() -> new ClassNotFoundException("Class not found with code: " + code));

        // Kiểm tra nếu người dùng đã tham gia lớp này chưa
        if (classMemberRepository.existsByClassroomAndAccount(classroom, user)) {
            throw new ClassAlreadyJoinedException("User is already a member of this class");
        }

        // Kiểm tra nếu người dùng là giáo viên của lớp này
        if (classroom.getTeacher().getId().equals(user.getId())) {
            throw new RuntimeException("Teacher cannot join their own class as a member");
        }

        // Thêm người dùng vào lớp học
        ClassMember member = new ClassMember();
        member.setClassroom(classroom);
        member.setAccount(user);
        classMemberRepository.save(member);

        return classroom;
    }

    /**
     * Sinh mã lớp học ngẫu nhiên (6 ký tự: chữ cái in hoa và số)
     */
    private String generateClassCode() {
        StringBuilder code = new StringBuilder(CODE_LENGTH);
        for (int i = 0; i < CODE_LENGTH; i++) {
            code.append(CHARACTERS.charAt(random.nextInt(CHARACTERS.length())));
        }
        return code.toString();
    }
}

