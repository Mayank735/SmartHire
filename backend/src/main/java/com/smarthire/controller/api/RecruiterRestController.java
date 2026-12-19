package com.smarthire.controller.api;

import com.smarthire.dto.ApiResponse;
import com.smarthire.dto.ApplicationDto;
import com.smarthire.dto.ApplicationStatusUpdateRequest;
import com.smarthire.dto.JobDto;
import com.smarthire.entity.Application;
import com.smarthire.entity.RecruiterProfile;
import com.smarthire.security.CustomUserDetails;
import com.smarthire.service.ApplicationService;
import com.smarthire.service.JobService;
import com.smarthire.service.RecruiterService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/recruiter")
public class RecruiterRestController {

    private final RecruiterService recruiterService;
    private final JobService jobService;
    private final ApplicationService applicationService;

    public RecruiterRestController(
            RecruiterService recruiterService,
            JobService jobService,
            ApplicationService applicationService
    ) {
        this.recruiterService = recruiterService;
        this.jobService = jobService;
        this.applicationService = applicationService;
    }

    @GetMapping("/jobs")
    public ResponseEntity<ApiResponse<List<JobDto>>> myJobs(
            @AuthenticationPrincipal CustomUserDetails userDetails
    ) {
        RecruiterProfile recruiter = recruiterService.getProfileByUser(userDetails.getUser());
        List<JobDto> jobs = jobService.getJobsByRecruiter(recruiter).stream()
                .map(JobDto::fromEntity)
                .toList();
        return ResponseEntity.ok(ApiResponse.ok(jobs));
    }

    @GetMapping("/applicants/{jobId}")
    public ResponseEntity<ApiResponse<List<ApplicationDto>>> applicantsForJob(
            @PathVariable Long jobId,
            @AuthenticationPrincipal CustomUserDetails userDetails
    ) {
        RecruiterProfile recruiter = recruiterService.getProfileByUser(userDetails.getUser());
        List<ApplicationDto> apps = applicationService.getApplicantsForJob(jobId, recruiter).stream()
                .map(ApplicationDto::fromEntity)
                .toList();
        return ResponseEntity.ok(ApiResponse.ok(apps));
    }

    @PutMapping("/applications/{applicationId}/status")
    public ResponseEntity<ApiResponse<ApplicationDto>> updateStatus(
            @PathVariable Long applicationId,
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @Valid @RequestBody ApplicationStatusUpdateRequest request
    ) {
        RecruiterProfile recruiter = recruiterService.getProfileByUser(userDetails.getUser());
        Application updated = applicationService.updateApplicationStatus(applicationId, recruiter, request.getStatus());
        return ResponseEntity.ok(ApiResponse.ok("Application status updated.", ApplicationDto.fromEntity(updated)));
    }
}
