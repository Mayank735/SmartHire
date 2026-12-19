package com.smarthire.repository;

import com.smarthire.entity.Job;
import com.smarthire.entity.JobStatus;
import com.smarthire.entity.RecruiterProfile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface JobRepository extends JpaRepository<Job, Long> {

    List<Job> findByStatusOrderByCreatedAtDesc(JobStatus status);

    List<Job> findByRecruiterOrderByCreatedAtDesc(RecruiterProfile recruiter);

    List<Job> findAllByOrderByCreatedAtDesc();

    long countByStatus(JobStatus status);

    long countByRecruiter(RecruiterProfile recruiter);

    long countByRecruiterAndStatus(RecruiterProfile recruiter, JobStatus status);

    @Query("SELECT j FROM Job j WHERE j.status = 'ACTIVE' " +
            "AND (:keyword IS NULL OR LOWER(j.title) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
            "     OR LOWER(j.description) LIKE LOWER(CONCAT('%', :keyword, '%'))) " +
            "AND (:skill IS NULL OR LOWER(j.requiredSkills) LIKE LOWER(CONCAT('%', :skill, '%'))) " +
            "AND (:location IS NULL OR LOWER(j.location) LIKE LOWER(CONCAT('%', :location, '%'))) " +
            "AND (:company IS NULL OR LOWER(j.companyName) LIKE LOWER(CONCAT('%', :company, '%'))) " +
            "AND (:jobType IS NULL OR LOWER(j.jobType) = LOWER(:jobType)) " +
            "ORDER BY j.createdAt DESC")
    List<Job> searchActiveJobs(
            @Param("keyword") String keyword,
            @Param("skill") String skill,
            @Param("location") String location,
            @Param("company") String company,
            @Param("jobType") String jobType
    );
}
