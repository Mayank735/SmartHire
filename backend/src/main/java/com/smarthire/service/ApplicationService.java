package com.smarthire.service;

import com.smarthire.dto.RecommendationResponse;
import com.smarthire.entity.*;
import com.smarthire.exception.BadRequestException;
import com.smarthire.exception.DuplicateResourceException;
import com.smarthire.exception.ResourceNotFoundException;
import com.smarthire.exception.UnauthorizedActionException;
import com.smarthire.repository.ApplicationRepository;
import com.smarthire.repository.SavedJobRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class ApplicationService {

    private final ApplicationRepository applicationRepository;
    private final SavedJobRepository savedJobRepository;
    private final JobService jobService;
    private final RecommendationService recommendationService;

    public ApplicationService(
            ApplicationRepository applicationRepository,
            SavedJobRepository savedJobRepository,
            JobService jobService,
            RecommendationService recommendationService
    ) {
        this.applicationRepository = applicationRepository;
        this.savedJobRepository = savedJobRepository;
        this.jobService = jobService;
        this.recommendationService = recommendationService;
    }

    @Transactional
    public Application applyForJob(StudentProfile student, Long jobId) {
        Job job = jobService.getJobById(jobId);
        if (job.getStatus() != JobStatus.ACTIVE) {
            throw new BadRequestException("This job posting is no longer accepting applications.");
        }
        if (applicationRepository.existsByStudentAndJob(student, job)) {
            throw new DuplicateResourceException("You have already applied for this job.");
        }

        RecommendationResponse score = recommendationService.getRecommendationForJob(student, job);
        Application application = new Application(student, job, score.getFinalMatchScore());
        return applicationRepository.save(application);
    }

    public List<Application> getStudentApplications(StudentProfile student) {
        return applicationRepository.findByStudentOrderByApplicationDateDesc(student);
    }

    public boolean hasApplied(StudentProfile student, Job job) {
        return applicationRepository.existsByStudentAndJob(student, job);
    }

    @Transactional
    public void withdrawApplication(Long applicationId, StudentProfile student) {
        Application app = applicationRepository.findById(applicationId)
                .orElseThrow(() -> new ResourceNotFoundException("Application not found."));
        if (!app.getStudent().getId().equals(student.getId())) {
            throw new UnauthorizedActionException("You are not authorized to withdraw this application.");
        }
        if (app.getApplicationStatus() == ApplicationStatus.SELECTED
                || app.getApplicationStatus() == ApplicationStatus.REJECTED) {
            throw new BadRequestException("This application can no longer be withdrawn.");
        }
        applicationRepository.delete(app);
    }

    public List<Application> getApplicantsForJob(Long jobId, RecruiterProfile recruiter) {
        Job job = jobService.getJobById(jobId);
        jobService.verifyOwnership(job, recruiter);
        return applicationRepository.findByJobOrderByMatchScoreDescApplicationDateDesc(job);
    }

    public List<Application> getApplicantsForRecruiter(RecruiterProfile recruiter) {
        return applicationRepository.findByRecruiter(recruiter);
    }

    @Transactional
    public Application updateApplicationStatus(
            Long applicationId,
            RecruiterProfile recruiter,
            ApplicationStatus newStatus
    ) {
        Application app = applicationRepository.findById(applicationId)
                .orElseThrow(() -> new ResourceNotFoundException("Application not found."));
        jobService.verifyOwnership(app.getJob(), recruiter);
        app.setApplicationStatus(newStatus);
        return applicationRepository.save(app);
    }

    @Transactional
    public boolean toggleSavedJob(StudentProfile student, Long jobId) {
        Job job = jobService.getJobById(jobId);
        return savedJobRepository.findByStudentAndJob(student, job)
                .map(existing -> {
                    savedJobRepository.delete(existing);
                    return false;
                })
                .orElseGet(() -> {
                    savedJobRepository.save(new SavedJob(student, job));
                    return true;
                });
    }

    public boolean isJobSaved(StudentProfile student, Job job) {
        return savedJobRepository.existsByStudentAndJob(student, job);
    }

    public List<SavedJob> getSavedJobs(StudentProfile student) {
        return savedJobRepository.findByStudentOrderBySavedAtDesc(student);
    }

    public Map<String, Long> getStudentStatusCounts(StudentProfile student) {
        Map<String, Long> counts = new LinkedHashMap<>();
        for (ApplicationStatus s : ApplicationStatus.values()) {
            counts.put(s.name(), applicationRepository.countByStudentAndApplicationStatus(student, s));
        }
        return counts;
    }

    public Map<String, Long> getRecruiterStatusCounts(RecruiterProfile recruiter) {
        Map<String, Long> counts = new LinkedHashMap<>();
        for (ApplicationStatus s : ApplicationStatus.values()) {
            counts.put(s.name(), applicationRepository.countByRecruiterAndStatus(recruiter, s));
        }
        return counts;
    }

    public Map<String, Long> getOverallStatusCounts() {
        Map<ApplicationStatus, Long> temp = new EnumMap<>(ApplicationStatus.class);
        for (ApplicationStatus s : ApplicationStatus.values()) {
            temp.put(s, 0L);
        }
        for (Application a : applicationRepository.findAll()) {
            temp.merge(a.getApplicationStatus(), 1L, Long::sum);
        }
        Map<String, Long> out = new LinkedHashMap<>();
        for (ApplicationStatus s : ApplicationStatus.values()) {
            out.put(s.name(), temp.get(s));
        }
        return out;
    }
}
