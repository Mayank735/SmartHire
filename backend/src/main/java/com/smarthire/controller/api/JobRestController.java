package com.smarthire.controller.api;

import com.smarthire.dto.ApiResponse;
import com.smarthire.dto.JobDto;
import com.smarthire.dto.JobRequest;
import com.smarthire.entity.Job;
import com.smarthire.entity.RecruiterProfile;
import com.smarthire.security.CustomUserDetails;
import com.smarthire.service.JobService;
import com.smarthire.service.RecruiterService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/jobs")
public class JobRestController {

    private final JobService jobService;
    private final RecruiterService recruiterService;

    public JobRestController(JobService jobService, RecruiterService recruiterService) {
        this.jobService = jobService;
        this.recruiterService = recruiterService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<JobDto>>> listJobs(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String skill,
            @RequestParam(required = false) String location,
            @RequestParam(required = false) String company,
            @RequestParam(required = false) String jobType
    ) {
        List<JobDto> jobs = jobService.searchActiveJobs(keyword, skill, location, company, jobType).stream()
                .map(JobDto::fromEntity)
                .toList();
        return ResponseEntity.ok(ApiResponse.ok(jobs));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<JobDto>> getJob(@PathVariable Long id) {
        Job job = jobService.getJobById(id);
        return ResponseEntity.ok(ApiResponse.ok(JobDto.fromEntity(job)));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<JobDto>> createJob(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @Valid @RequestBody JobRequest request
    ) {
        RecruiterProfile recruiter = recruiterService.getProfileByUser(userDetails.getUser());
        Job created = jobService.createJob(recruiter, request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Job created successfully.", JobDto.fromEntity(created)));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<JobDto>> updateJob(
            @PathVariable Long id,
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @Valid @RequestBody JobRequest request
    ) {
        RecruiterProfile recruiter = recruiterService.getProfileByUser(userDetails.getUser());
        Job updated = jobService.updateJob(id, recruiter, request);
        return ResponseEntity.ok(ApiResponse.ok("Job updated successfully.", JobDto.fromEntity(updated)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteJob(
            @PathVariable Long id,
            @AuthenticationPrincipal CustomUserDetails userDetails
    ) {
        RecruiterProfile recruiter = recruiterService.getProfileByUser(userDetails.getUser());
        jobService.deleteJob(id, recruiter);
        return ResponseEntity.ok(ApiResponse.ok("Job deleted successfully.", null));
    }
}
