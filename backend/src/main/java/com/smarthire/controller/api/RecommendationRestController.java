package com.smarthire.controller.api;

import com.smarthire.dto.ApiResponse;
import com.smarthire.dto.RecommendationResponse;
import com.smarthire.entity.Job;
import com.smarthire.entity.StudentProfile;
import com.smarthire.security.CustomUserDetails;
import com.smarthire.service.JobService;
import com.smarthire.service.RecommendationService;
import com.smarthire.service.StudentService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/recommendations")
public class RecommendationRestController {

    private final RecommendationService recommendationService;
    private final StudentService studentService;
    private final JobService jobService;

    public RecommendationRestController(
            RecommendationService recommendationService,
            StudentService studentService,
            JobService jobService
    ) {
        this.recommendationService = recommendationService;
        this.studentService = studentService;
        this.jobService = jobService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<RecommendationResponse>>> getRecommendations(
            @AuthenticationPrincipal CustomUserDetails userDetails
    ) {
        StudentProfile student = studentService.getProfileByUser(userDetails.getUser());
        List<Job> activeJobs = jobService.getAllActiveJobs();
        List<RecommendationResponse> recs = recommendationService.getRecommendations(student, activeJobs, false);
        return ResponseEntity.ok(ApiResponse.ok(recs));
    }

    @GetMapping("/{jobId}")
    public ResponseEntity<ApiResponse<RecommendationResponse>> getRecommendationForJob(
            @PathVariable Long jobId,
            @AuthenticationPrincipal CustomUserDetails userDetails
    ) {
        StudentProfile student = studentService.getProfileByUser(userDetails.getUser());
        Job job = jobService.getJobById(jobId);
        RecommendationResponse rec = recommendationService.getRecommendationForJob(student, job);
        return ResponseEntity.ok(ApiResponse.ok(rec));
    }
}
