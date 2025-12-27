package com.ptit.englishlearningsuite.repository;

import com.ptit.englishlearningsuite.entity.Test;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TestRepository extends JpaRepository<Test, Long> {
    
    /**
     * Tìm các bài thi mà người dùng có quyền truy cập:
     * - Bài thi công khai (isPrivate = false hoặc null)
     * - HOẶC bài thi của giáo viên mà người dùng đang tham gia lớp học
     */
    @Query("SELECT DISTINCT t FROM Test t " +
           "WHERE (t.isPrivate = false OR t.isPrivate IS NULL) " +
           "OR (t.teacher IS NOT NULL AND t.teacher.id IN (" +
           "    SELECT c.teacher.id FROM Classroom c " +
           "    JOIN c.classMembers cm " +
           "    WHERE cm.account.id = :accountId" +
           "))")
    List<Test> findAccessibleTests(@Param("accountId") Long accountId);
    
    /**
     * Tìm các bài thi riêng tư của một giáo viên
     */
    @Query("SELECT t FROM Test t WHERE t.isPrivate = true AND t.teacher.id = :teacherId")
    List<Test> findPrivateTestsByTeacher(@Param("teacherId") Long teacherId);
    
    /**
     * Tìm tất cả bài thi của một giáo viên (cả private và public)
     */
    @Query("SELECT t FROM Test t WHERE t.teacher.id = :teacherId")
    List<Test> findAllTestsByTeacher(@Param("teacherId") Long teacherId);
}