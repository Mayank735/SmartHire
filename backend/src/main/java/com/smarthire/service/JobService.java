package com.smarthire.service;

import com.smarthire.dto.JobRequest;
import com.smarthire.entity.Job;
import com.smarthire.entity.JobStatus;
import com.smarthire.entity.RecruiterProfile;
import com.smarthire.exception.ResourceNotFoundException;
import com.smarthire.exception.UnauthorizedActionException;
import com.smarthire.repository.JobRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class JobService {

    private final JobRepository jobRepository;

    public JobService(JobRepository jobRepository) {
        this.jobRepository = jobRepository;
    }

    public List<Job> getAllActiveJobs() {
        return jobRepository.findByStatusOrderByCreatedAtDesc(JobStatus.ACTIVE);
    }

    public List<Job> getAllJobs() {
        return jobRepository.findAllByOrderByCreatedAtDesc();
    }

    public List<Job> searchActiveJobs(String keyword, String skill, String location, String company, String jobType) {
        return jobRepository.searchActiveJobs(
                blankToNull(keyword),
                blankToNull(skill),
                blankToNull(location),
                blankToNull(company),
                blankToNull(jobType)
        );
    }

    public Job getJobById(Long id) {
        return jobRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Job not found with ID: " + id));
    }

    public List<Job> getJobsByRecruiter(RecruiterProfile recruiter) {
        return jobRepository.findByRecruiterOrderByCreatedAtDesc(recruiter);
    }

    @Transactional
    public Job createJob(RecruiterProfile recruiter, JobRequest request) {
        Job job = new Job();
        job.setRecruiter(recruiter);
        applyJobRequest(job, request, recruiter.getCompanyName());
        job.setStatus(request.getStatus() == null ? JobStatus.ACTIVE : request.getStatus());
        return jobRepository.save(job);
    }

    @Transactional
    public Job updateJob(Long jobId, RecruiterProfile recruiter, JobRequest request) {
        Job job = getJobById(jobId);
        verifyOwnership(job, recruiter);
        applyJobRequest(job, request, recruiter.getCompanyName());
        if (request.getStatus() != null) {
            job.setStatus(request.getStatus());
        }
        return jobRepository.save(job);
    }

    @Transactional
    public void toggleJobStatus(Long jobId, RecruiterProfile recruiter) {
        Job job = getJobById(jobId);
        verifyOwnership(job, recruiter);
        job.setStatus(job.getStatus() == JobStatus.ACTIVE ? JobStatus.INACTIVE : JobStatus.ACTIVE);
        jobRepository.save(job);
    }

    @Transactional
    public void deleteJob(Long jobId, RecruiterProfile recruiter) {
        Job job = getJobById(jobId);
        verifyOwnership(job, recruiter);
        jobRepository.delete(job);
    }

    @Transactional
    public Job setJobStatusByAdmin(Long jobId, JobStatus status) {
        Job job = getJobById(jobId);
        job.setStatus(status);
        return jobRepository.save(job);
    }

    public void verifyOwnership(Job job, RecruiterProfile recruiter) {
        if (job.getRecruiter() == null || !job.getRecruiter().getId().equals(recruiter.getId())) {
            throw new UnauthorizedActionException("You are not authorized to modify this job posting.");
        }
    }

    private void applyJobRequest(Job job, JobRequest request, String defaultCompany) {
        job.setTitle(request.getTitle().trim());
        String company = blankToNull(request.getCompanyName());
        job.setCompanyName(company != null ? company : defaultCompany);
        job.setDescription(request.getDescription().trim());
        job.setRequiredSkills(request.getRequiredSkills().trim());
        job.setLocation(request.getLocation().trim());
        job.setJobType(request.getJobType().trim());
        job.setSalaryRange(blankToNull(request.getSalaryRange()));
        job.setExperienceRequired(blankToNull(request.getExperienceRequired()));
        job.setApplicationDeadline(request.getApplicationDeadline());
    }

    private String blankToNull(String value) {
        if (value == null) return null;
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
