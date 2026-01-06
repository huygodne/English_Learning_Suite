package com.ptit.englishlearningsuite.repository;

import com.ptit.englishlearningsuite.entity.Test;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TestRepository extends JpaRepository<Test, Long> {
    
    @Query("SELECT DISTINCT t FROM Test t " +
           "WHERE (t.isPrivate = false OR t.isPrivate IS NULL) " +
           "OR (t.teacher IS NOT NULL AND t.teacher.id IN (" +
           "    SELECT c.teacher.id FROM Classroom c " +
           "    JOIN c.classMembers cm " +
           "    WHERE cm.account.id = :accountId" +
           "))")
    List<Test> findAccessibleTests(@Param("accountId") Long accountId);
    
    @Query("SELECT t FROM Test t WHERE t.isPrivate = true AND t.teacher.id = :teacherId")
    List<Test> findPrivateTestsByTeacher(@Param("teacherId") Long teacherId);
    
    @Query("SELECT t FROM Test t WHERE t.teacher.id = :teacherId")
    List<Test> findAllTestsByTeacher(@Param("teacherId") Long teacherId);
    
    @Query("SELECT t FROM Test t WHERE t.classroom.id = :classroomId")
    List<Test> findByClassroomId(@Param("classroomId") Long classroomId);
}