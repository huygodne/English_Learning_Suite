package com.ptit.englishlearningsuite.repository;

import com.ptit.englishlearningsuite.entity.Lesson;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface LessonRepository extends JpaRepository<Lesson, Long> {
    
    /**
     * Tìm các bài học mà người dùng có quyền truy cập:
     * - Bài học công khai (isPrivate = false hoặc null)
     * - HOẶC bài học của giáo viên mà người dùng đang tham gia lớp học
     */
    @Query("SELECT DISTINCT l FROM Lesson l " +
           "WHERE (l.isPrivate = false OR l.isPrivate IS NULL) " +
           "OR (l.teacher IS NOT NULL AND l.teacher.id IN (" +
           "    SELECT c.teacher.id FROM Classroom c " +
           "    JOIN c.classMembers cm " +
           "    WHERE cm.account.id = :accountId" +
           "))")
    List<Lesson> findAccessibleLessons(@Param("accountId") Long accountId);
    
    /**
     * Tìm các bài học riêng tư của một giáo viên
     */
    @Query("SELECT l FROM Lesson l WHERE l.isPrivate = true AND l.teacher.id = :teacherId")
    List<Lesson> findPrivateLessonsByTeacher(@Param("teacherId") Long teacherId);
    
    /**
     * Tìm tất cả bài học của một giáo viên (cả private và public)
     */
    @Query("SELECT l FROM Lesson l WHERE l.teacher.id = :teacherId")
    List<Lesson> findAllLessonsByTeacher(@Param("teacherId") Long teacherId);
    
    /**
     * Tìm bài học theo ID và load tất cả vocabularies, grammars, conversations, practiceQuestions
     * Sử dụng JOIN FETCH để tránh LazyInitializationException
     */
    @Query("SELECT DISTINCT l FROM Lesson l " +
           "LEFT JOIN FETCH l.vocabularies " +
           "LEFT JOIN FETCH l.grammars " +
           "LEFT JOIN FETCH l.conversations c " +
           "LEFT JOIN FETCH c.sentences " +
           "LEFT JOIN FETCH l.practiceQuestions pq " +
           "LEFT JOIN FETCH pq.answerOptions " +
           "WHERE l.id = :id")
    java.util.Optional<Lesson> findByIdWithDetails(@Param("id") Long id);
}