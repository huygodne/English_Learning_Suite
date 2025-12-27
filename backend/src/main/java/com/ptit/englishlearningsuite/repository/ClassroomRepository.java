package com.ptit.englishlearningsuite.repository;

import com.ptit.englishlearningsuite.entity.Classroom;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ClassroomRepository extends JpaRepository<Classroom, Long> {
    /**
     * Tìm lớp học theo mã lớp (class code)
     */
    Optional<Classroom> findByClassCode(String classCode);
}


