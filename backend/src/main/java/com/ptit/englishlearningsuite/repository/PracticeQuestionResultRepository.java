package com.ptit.englishlearningsuite.repository;

import com.ptit.englishlearningsuite.entity.Account;
import com.ptit.englishlearningsuite.entity.Lesson;
import com.ptit.englishlearningsuite.entity.PracticeQuestionResult;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PracticeQuestionResultRepository extends JpaRepository<PracticeQuestionResult, Long> {
    Optional<PracticeQuestionResult> findByAccountAndLessonAndQuestion(Account account, Lesson lesson, com.ptit.englishlearningsuite.entity.Question question);
    
    List<PracticeQuestionResult> findByAccountAndLesson(Account account, Lesson lesson);
    
    long countByAccountAndLessonAndIsCorrect(Account account, Lesson lesson, Boolean isCorrect);
}

