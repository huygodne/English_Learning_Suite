package com.ptit.englishlearningsuite.repository;

import com.ptit.englishlearningsuite.entity.Account;
import com.ptit.englishlearningsuite.entity.Vocabulary;
import com.ptit.englishlearningsuite.entity.VocabularyProgress;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface VocabularyProgressRepository extends JpaRepository<VocabularyProgress, Long> {
    Optional<VocabularyProgress> findByAccountAndVocabulary(Account account, Vocabulary vocabulary);

    List<VocabularyProgress> findAllByAccountAndVocabularyLessonId(Account account, Long lessonId);
    
    // Count remembered vocabularies for a lesson
    @Query("SELECT COUNT(vp) FROM VocabularyProgress vp " +
           "WHERE vp.account = :account AND vp.vocabulary.lesson.id = :lessonId AND vp.remembered = true")
    long countRememberedVocabulariesByAccountAndLesson(@Param("account") Account account, @Param("lessonId") Long lessonId);
}












