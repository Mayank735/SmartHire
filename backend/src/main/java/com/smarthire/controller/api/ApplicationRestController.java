package com.smarthire.controller.api;

import com.smarthire.dto.ApiResponse;
import com.smarthire.dto.ApplicationDto;
import com.smarthire.entity.Application;
import com.smarthire.entity.StudentProfile;
import com.smarthire.security.CustomUserDetails;
import com.smarthire.service.ApplicationService;
import com.smarthire.service.StudentService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/applications")
public class ApplicationRestController {

    private final ApplicationService applicationService;
    private final StudentService studentService;

    public ApplicationRestController(ApplicationService applicationService, StudentService studentService) {
        this.applicationService = applicationService;
        this.studentService = studentService;
    }

    @PostMapping("/{jobId}")
    public ResponseEntity<ApiResponse<ApplicationDto>> apply(
            @PathVariable Long jobId,
            @AuthenticationPrincipal CustomUserDetails userDetails
    ) {
        StudentProfile student = studentService.getProfileByUser(userDetails.getUser());
        Application app = applicationService.applyForJob(student, jobId);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Application submitted successfully.", ApplicationDto.fromEntity(app)));
    }

    @GetMapping("/my")
    public ResponseEntity<ApiResponse<List<ApplicationDto>>> myApplications(
            @AuthenticationPrincipal CustomUserDetails userDetails
    ) {
        StudentProfile student = studentService.getProfileByUser(userDetails.getUser());
        List<ApplicationDto> list = applicationService.getStudentApplications(student).stream()
                .map(ApplicationDto::fromEntity)
                .toList();
        return ResponseEntity.ok(ApiResponse.ok(list));
    }

    @PutMapping("/{id}/withdraw")
    public ResponseEntity<ApiResponse<Void>> withdraw(
            @PathVariable Long id,
            @AuthenticationPrincipal CustomUserDetails userDetails
    ) {
        StudentProfile student = studentService.getProfileByUser(userDetails.getUser());
        applicationService.withdrawApplication(id, student);
        return ResponseEntity.ok(ApiResponse.ok("Application withdrawn successfully.", null));
    }
}
