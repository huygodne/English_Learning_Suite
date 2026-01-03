package com.ptit.englishlearningsuite.repository;

import com.ptit.englishlearningsuite.entity.Account;
import com.ptit.englishlearningsuite.entity.Lesson;
import com.ptit.englishlearningsuite.entity.LessonProgress;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface LessonProgressRepository extends JpaRepository<LessonProgress, Long> {
    Optional<LessonProgress> findByAccountAndLesson(Account account, Lesson lesson);
    List<LessonProgress> findAllByAccount(Account account);
    List<LessonProgress> findAllByAccountOrderByCompletedAtAsc(Account account);
    
    @Query("SELECT lp FROM LessonProgress lp WHERE lp.completedAt >= :startDate AND lp.completedAt < :endDate AND lp.isCompleted = true")
    List<LessonProgress> findCompletedByCompletedAtBetween(@Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);
    
    List<LessonProgress> findAllByLesson(Lesson lesson);
    List<LessonProgress> findAllByLessonAndIsCompleted(Lesson lesson, boolean isCompleted);
    
    // Get distinct active user IDs in last 30 days (users with at least 1 completed lesson)
    @Query("SELECT DISTINCT lp.account.id FROM LessonProgress lp WHERE " +
           "lp.completedAt >= :startDate AND lp.isCompleted = true")
    List<Long> findDistinctActiveUserIdsInPeriod(@Param("startDate") LocalDateTime startDate);
    
    // Get total study time (seconds) grouped by user in last 30 days
    // Include records with timeSpentSeconds >= 0 (not just > 0) to capture all completed lessons
    @Query("SELECT lp.account.id, COALESCE(SUM(lp.timeSpentSeconds), 0) FROM LessonProgress lp " +
           "WHERE lp.timeSpentSeconds IS NOT NULL " +
           "AND lp.completedAt >= :startDate AND lp.isCompleted = true " +
           "GROUP BY lp.account.id")
    List<Object[]> getTotalStudyTimeByUser(@Param("startDate") LocalDateTime startDate);
    
    // Get completed dates by user in last 30 days (we'll count distinct dates in Java)
    @Query("SELECT lp.account.id, lp.completedAt FROM LessonProgress lp " +
           "WHERE lp.completedAt >= :startDate AND lp.isCompleted = true " +
           "ORDER BY lp.account.id, lp.completedAt")
    List<Object[]> getCompletedDatesByUser(@Param("startDate") LocalDateTime startDate);
}