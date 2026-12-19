package com.smarthire.repository;

import com.smarthire.entity.Job;
import com.smarthire.entity.SavedJob;
import com.smarthire.entity.StudentProfile;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface SavedJobRepository extends JpaRepository<SavedJob, Long> {
    boolean existsByStudentAndJob(StudentProfile student, Job job);
    Optional<SavedJob> findByStudentAndJob(StudentProfile student, Job job);
    List<SavedJob> findByStudentOrderBySavedAtDesc(StudentProfile student);
    long countByStudent(StudentProfile student);
}
