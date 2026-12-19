package com.smarthire.service;

import com.smarthire.dto.RecommendationResponse;
import com.smarthire.entity.*;
import com.smarthire.exception.DuplicateResourceException;
import com.smarthire.exception.UnauthorizedActionException;
import com.smarthire.repository.ApplicationRepository;
import com.smarthire.repository.SavedJobRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ApplicationServiceTest {

    @Mock private ApplicationRepository applicationRepository;
    @Mock private SavedJobRepository savedJobRepository;
    @Mock private JobService jobService;
    @Mock private RecommendationService recommendationService;

    @InjectMocks private ApplicationService applicationService;

    @Test
    void applyForJob_storesApplicationWithMatchScore() {
        StudentProfile student = new StudentProfile();
        student.setId(1L);
        Job job = new Job();
        job.setId(2L);
        job.setStatus(JobStatus.ACTIVE);

        RecommendationResponse rec = new RecommendationResponse();
        rec.setFinalMatchScore(82.5);

        when(jobService.getJobById(2L)).thenReturn(job);
        when(applicationRepository.existsByStudentAndJob(student, job)).thenReturn(false);
        when(recommendationService.getRecommendationForJob(student, job)).thenReturn(rec);
        when(applicationRepository.save(any(Application.class))).thenAnswer(inv -> inv.getArgument(0));

        Application saved = applicationService.applyForJob(student, 2L);

        assertEquals(82.5, saved.getMatchScore());
        assertEquals(ApplicationStatus.APPLIED, saved.getApplicationStatus());
    }

    @Test
    void applyForJob_preventsDuplicateApplication() {
        StudentProfile student = new StudentProfile();
        student.setId(1L);
        Job job = new Job();
        job.setId(2L);
        job.setStatus(JobStatus.ACTIVE);

        when(jobService.getJobById(2L)).thenReturn(job);
        when(applicationRepository.existsByStudentAndJob(student, job)).thenReturn(true);

        assertThrows(DuplicateResourceException.class, () -> applicationService.applyForJob(student, 2L));
        verify(applicationRepository, never()).save(any());
    }

    @Test
    void updateStatus_enforcesRecruiterOwnership() {
        RecruiterProfile intruder = new RecruiterProfile();
        intruder.setId(99L);
        Job job = new Job();
        job.setId(5L);
        Application app = new Application();
        app.setId(10L);
        app.setJob(job);

        when(applicationRepository.findById(10L)).thenReturn(Optional.of(app));
        doThrow(new UnauthorizedActionException("Forbidden")).when(jobService).verifyOwnership(job, intruder);

        assertThrows(UnauthorizedActionException.class,
                () -> applicationService.updateApplicationStatus(10L, intruder, ApplicationStatus.SHORTLISTED));
    }
}
