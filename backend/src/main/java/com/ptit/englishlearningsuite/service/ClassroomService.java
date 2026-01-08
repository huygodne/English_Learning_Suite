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

    private String generateUniqueClassCode() {
        String classCode;
        int attempts = 0;
        do {
            classCode = generateClassCode();
            attempts++;
            if (attempts > 100) {
                throw new RuntimeException("Không thể tạo mã lớp duy nhất sau 100 lần thử.");
            }
        } while (classroomRepository.findByClassCode(classCode).isPresent());
        return classCode;
    }

    @Transactional
    public Classroom createClass(String name, Account teacher) {
        String role = teacher.getRole() != null ? teacher.getRole().toUpperCase().trim() : "USER";
        if (!"TEACHER".equals(role) && !"ADMIN".equals(role)) {
            throw new UnauthorizedRoleException("Chỉ giáo viên mới có thể tạo lớp học. Chức vụ hiện tại: " + role);
        }

        String classCode = generateUniqueClassCode();

        Classroom classroom = new Classroom();
        classroom.setClassName(name);
        classroom.setClassCode(classCode);
        classroom.setTeacher(teacher);

        return classroomRepository.save(classroom);
    }

    @Transactional
    public Classroom joinClass(String code, Account user) {
        Classroom classroom = classroomRepository.findByClassCode(code)
                .orElseThrow(() -> new ClassNotFoundException("Không tìm thấy lớp với mã: " + code));

        if (classMemberRepository.existsByClassroomAndAccount(classroom, user)) {
            throw new ClassAlreadyJoinedException("Người dùng đã là thành viên của lớp này.");
        }

        if (classroom.getTeacher().getId().equals(user.getId())) {
            throw new RuntimeException("Giáo viên không thể tham gia lớp học của chính mình với tư cách là thành viên.");
        }

        ClassMember member = new ClassMember();
        member.setClassroom(classroom);
        member.setAccount(user);
        classMemberRepository.save(member);

        return classroom;
    }

    private String generateClassCode() {
        StringBuilder code = new StringBuilder(CODE_LENGTH);
        for (int i = 0; i < CODE_LENGTH; i++) {
            code.append(CHARACTERS.charAt(random.nextInt(CHARACTERS.length())));
        }
        return code.toString();
    }
}

