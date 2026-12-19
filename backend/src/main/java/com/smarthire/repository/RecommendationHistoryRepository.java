package com.smarthire.repository;

import com.smarthire.entity.RecommendationHistory;
import com.smarthire.entity.StudentProfile;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RecommendationHistoryRepository extends JpaRepository<RecommendationHistory, Long> {
    List<RecommendationHistory> findTop20ByStudentOrderByCreatedAtDesc(StudentProfile student);
    void deleteByStudent(StudentProfile student);
}
