package com.smarthire.controller.api;

import com.smarthire.dto.ApiResponse;
import com.smarthire.dto.StudentProfileDto;
import com.smarthire.entity.Skill;
import com.smarthire.entity.StudentProfile;
import com.smarthire.security.CustomUserDetails;
import com.smarthire.service.StudentService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/students")
public class StudentRestController {

    private final StudentService studentService;

    public StudentRestController(StudentService studentService) {
        this.studentService = studentService;
    }

    @GetMapping("/profile")
    public ResponseEntity<ApiResponse<StudentProfileDto>> getProfile(
            @AuthenticationPrincipal CustomUserDetails userDetails
    ) {
        StudentProfile profile = studentService.getProfileByUser(userDetails.getUser());
        return ResponseEntity.ok(ApiResponse.ok(StudentProfileDto.fromEntity(profile)));
    }

    @PutMapping("/profile")
    public ResponseEntity<ApiResponse<StudentProfileDto>> updateProfile(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @Valid @RequestBody StudentProfileDto request
    ) {
        StudentProfile updated = studentService.updateProfile(userDetails.getUser(), request, null);
        return ResponseEntity.ok(ApiResponse.ok("Profile updated successfully.", StudentProfileDto.fromEntity(updated)));
    }

    @GetMapping("/skills")
    public ResponseEntity<ApiResponse<List<String>>> getSkills(
            @AuthenticationPrincipal CustomUserDetails userDetails
    ) {
        StudentProfile profile = studentService.getProfileByUser(userDetails.getUser());
        List<String> skills = profile.getSkills().stream()
                .map(Skill::getSkillName)
                .sorted(String::compareToIgnoreCase)
                .toList();
        return ResponseEntity.ok(ApiResponse.ok(skills));
    }
}
