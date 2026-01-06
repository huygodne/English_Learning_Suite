package com.ptit.englishlearningsuite.repository;

import com.ptit.englishlearningsuite.entity.Lesson;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface LessonRepository extends JpaRepository<Lesson, Long> {
    
    @Query("SELECT DISTINCT l FROM Lesson l " +
           "WHERE (l.isPrivate = false OR l.isPrivate IS NULL) " +
           "OR (l.teacher IS NOT NULL AND l.teacher.id IN (" +
           "    SELECT c.teacher.id FROM Classroom c " +
           "    JOIN c.classMembers cm " +
           "    WHERE cm.account.id = :accountId" +
           "))")
    List<Lesson> findAccessibleLessons(@Param("accountId") Long accountId);
    
    @Query("SELECT l FROM Lesson l WHERE l.isPrivate = true AND l.teacher.id = :teacherId")
    List<Lesson> findPrivateLessonsByTeacher(@Param("teacherId") Long teacherId);
    
    @Query("SELECT l FROM Lesson l WHERE l.teacher.id = :teacherId")
    List<Lesson> findAllLessonsByTeacher(@Param("teacherId") Long teacherId);
    
    @Query("SELECT DISTINCT l FROM Lesson l " +
           "LEFT JOIN FETCH l.vocabularies " +
           "LEFT JOIN FETCH l.grammars " +
           "LEFT JOIN FETCH l.conversations c " +
           "LEFT JOIN FETCH c.sentences " +
           "LEFT JOIN FETCH l.practiceQuestions pq " +
           "LEFT JOIN FETCH pq.answerOptions " +
           "WHERE l.id = :id")
    java.util.Optional<Lesson> findByIdWithDetails(@Param("id") Long id);
    
    @Query("SELECT l FROM Lesson l WHERE l.classroom.id = :classroomId")
    List<Lesson> findByClassroomId(@Param("classroomId") Long classroomId);
}