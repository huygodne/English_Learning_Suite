package com.ptit.englishlearningsuite.repository;

import com.ptit.englishlearningsuite.entity.Account;
import com.ptit.englishlearningsuite.entity.ClassMember;
import com.ptit.englishlearningsuite.entity.Classroom;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ClassMemberRepository extends JpaRepository<ClassMember, Long> {
    /**
     * Kiểm tra xem một người dùng đã tham gia lớp học chưa
     */
    boolean existsByClassroomAndAccount(Classroom classroom, Account account);
    
    /**
     * Tìm tất cả thành viên của một lớp học
     */
    List<ClassMember> findByClassroom(Classroom classroom);
    
    /**
     * Tìm tất cả lớp học mà một người dùng đã tham gia
     */
    List<ClassMember> findByAccount(Account account);
}
