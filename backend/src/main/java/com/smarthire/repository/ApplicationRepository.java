package com.smarthire.repository;

import com.smarthire.entity.Application;
import com.smarthire.entity.ApplicationStatus;
import com.smarthire.entity.Job;
import com.smarthire.entity.RecruiterProfile;
import com.smarthire.entity.StudentProfile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ApplicationRepository extends JpaRepository<Application, Long> {

    boolean existsByStudentAndJob(StudentProfile student, Job job);

    Optional<Application> findByStudentAndJob(StudentProfile student, Job job);

    List<Application> findByStudentOrderByApplicationDateDesc(StudentProfile student);

    List<Application> findByJobOrderByMatchScoreDescApplicationDateDesc(Job job);

    long countByStudent(StudentProfile student);

    long countByStudentAndApplicationStatus(StudentProfile student, ApplicationStatus status);

    long countByJob(Job job);

    @Query("SELECT a FROM Application a WHERE a.job.recruiter = :recruiter ORDER BY a.matchScore DESC, a.applicationDate DESC")
    List<Application> findByRecruiter(@Param("recruiter") RecruiterProfile recruiter);

    @Query("SELECT COUNT(a) FROM Application a WHERE a.job.recruiter = :recruiter")
    long countByRecruiter(@Param("recruiter") RecruiterProfile recruiter);

    @Query("SELECT COUNT(a) FROM Application a WHERE a.job.recruiter = :recruiter AND a.applicationStatus = :status")
    long countByRecruiterAndStatus(@Param("recruiter") RecruiterProfile recruiter, @Param("status") ApplicationStatus status);
}
