package com.smarthire.service;

import com.smarthire.dto.JobRequest;
import com.smarthire.entity.Job;
import com.smarthire.entity.JobStatus;
import com.smarthire.entity.RecruiterProfile;
import com.smarthire.exception.UnauthorizedActionException;
import com.smarthire.repository.JobRepository;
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
class JobServiceTest {

    @Mock private JobRepository jobRepository;
    @InjectMocks private JobService jobService;

    @Test
    void createJob_savesActiveJobForRecruiter() {
        RecruiterProfile recruiter = new RecruiterProfile();
        recruiter.setId(10L);
        recruiter.setCompanyName("TechNova");

        JobRequest req = new JobRequest();
        req.setTitle("Java Backend Intern");
        req.setDescription("Build REST APIs with Spring Boot.");
        req.setRequiredSkills("Java, Spring Boot, SQL");
        req.setLocation("Bengaluru");
        req.setJobType("Internship");

        when(jobRepository.save(any(Job.class))).thenAnswer(inv -> inv.getArgument(0));

        Job created = jobService.createJob(recruiter, req);

        assertEquals("Java Backend Intern", created.getTitle());
        assertEquals("TechNova", created.getCompanyName());
        assertEquals(JobStatus.ACTIVE, created.getStatus());
        verify(jobRepository, times(1)).save(any(Job.class));
    }

    @Test
    void updateJob_unauthorizedRecruiterThrowsForbidden() {
        RecruiterProfile owner = new RecruiterProfile();
        owner.setId(1L);
        RecruiterProfile intruder = new RecruiterProfile();
        intruder.setId(2L);

        Job existing = new Job();
        existing.setId(55L);
        existing.setRecruiter(owner);

        when(jobRepository.findById(55L)).thenReturn(Optional.of(existing));

        JobRequest req = new JobRequest();
        req.setTitle("Hijacked");
        req.setDescription("Desc");
        req.setRequiredSkills("Java");
        req.setLocation("Remote");
        req.setJobType("Full-Time");

        assertThrows(UnauthorizedActionException.class, () -> jobService.updateJob(55L, intruder, req));
        verify(jobRepository, never()).save(any(Job.class));
    }
}
