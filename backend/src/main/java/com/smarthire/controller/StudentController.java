package com.smarthire.controller;

import com.smarthire.dto.RecommendationResponse;
import com.smarthire.dto.StudentProfileDto;
import com.smarthire.entity.Application;
import com.smarthire.entity.ApplicationStatus;
import com.smarthire.entity.Job;
import com.smarthire.entity.SavedJob;
import com.smarthire.entity.StudentProfile;
import com.smarthire.exception.BadRequestException;
import com.smarthire.exception.DuplicateResourceException;
import com.smarthire.security.CustomUserDetails;
import com.smarthire.service.ApplicationService;
import com.smarthire.service.JobService;
import com.smarthire.service.RecommendationService;
import com.smarthire.service.StudentService;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/student")
public class StudentController {

    private final StudentService studentService;
    private final JobService jobService;
    private final RecommendationService recommendationService;
    private final ApplicationService applicationService;

    public StudentController(
            StudentService studentService,
            JobService jobService,
            RecommendationService recommendationService,
            ApplicationService applicationService
    ) {
        this.studentService = studentService;
        this.jobService = jobService;
        this.recommendationService = recommendationService;
        this.applicationService = applicationService;
    }

    @GetMapping("/dashboard")
    public String dashboard(@AuthenticationPrincipal CustomUserDetails userDetails, Model model) {
        StudentProfile student = studentService.getProfileByUser(userDetails.getUser());
        List<Job> activeJobs = jobService.getAllActiveJobs();
        List<RecommendationResponse> recommendations = recommendationService.getRecommendations(student, activeJobs, false);
        List<Application> applications = applicationService.getStudentApplications(student);
        List<SavedJob> savedJobs = applicationService.getSavedJobs(student);
        Map<String, Long> statusCounts = applicationService.getStudentStatusCounts(student);

        model.addAttribute("student", StudentProfileDto.fromEntity(student));
        model.addAttribute("profileCompletion", student.calculateCompletionPercentage());
        model.addAttribute("recommendedJobs", recommendations.stream().limit(4).toList());
        model.addAttribute("recentJobs", activeJobs.stream().limit(4).toList());
        model.addAttribute("applicationCount", applications.size());
        model.addAttribute("shortlistedCount", statusCounts.getOrDefault(ApplicationStatus.SHORTLISTED.name(), 0L));
        model.addAttribute("savedJobCount", savedJobs.size());
        model.addAttribute("statusCounts", statusCounts);
        model.addAttribute("scoringEngine", recommendations.isEmpty() ? "N/A" : recommendations.get(0).getScoringEngine());
        return "student/dashboard";
    }

    @GetMapping("/profile")
    public String profileForm(@AuthenticationPrincipal CustomUserDetails userDetails, Model model) {
        StudentProfile student = studentService.getProfileByUser(userDetails.getUser());
        model.addAttribute("profile", StudentProfileDto.fromEntity(student));
        model.addAttribute("availableSkills", studentService.getAllSkillNames());
        return "student/profile";
    }

    @PostMapping("/profile")
    public String updateProfile(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @Valid @ModelAttribute("profile") StudentProfileDto profileDto,
            BindingResult bindingResult,
            @RequestParam(value = "resumeFile", required = false) MultipartFile resumeFile,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("availableSkills", studentService.getAllSkillNames());
            return "student/profile";
        }
        try {
            studentService.updateProfile(userDetails.getUser(), profileDto, resumeFile);
            redirectAttributes.addFlashAttribute("successMessage", "Your profile has been updated successfully.");
            return "redirect:/student/profile";
        } catch (BadRequestException ex) {
            model.addAttribute("errorMessage", ex.getMessage());
            model.addAttribute("availableSkills", studentService.getAllSkillNames());
            return "student/profile";
        }
    }

    @GetMapping("/recommendations")
    public String recommendations(@AuthenticationPrincipal CustomUserDetails userDetails, Model model) {
        StudentProfile student = studentService.getProfileByUser(userDetails.getUser());
        List<Job> activeJobs = jobService.getAllActiveJobs();
        List<RecommendationResponse> recommendations = recommendationService.getRecommendations(student, activeJobs, true);

        model.addAttribute("student", StudentProfileDto.fromEntity(student));
        model.addAttribute("recommendations", recommendations);
        model.addAttribute("scoringEngine", recommendations.isEmpty() ? "N/A" : recommendations.get(0).getScoringEngine());
        return "student/recommendations";
    }

    @GetMapping("/applications")
    public String myApplications(@AuthenticationPrincipal CustomUserDetails userDetails, Model model) {
        StudentProfile student = studentService.getProfileByUser(userDetails.getUser());
        model.addAttribute("applications", applicationService.getStudentApplications(student));
        return "student/applications";
    }

    @PostMapping("/jobs/{jobId}/apply")
    public String apply(
            @PathVariable Long jobId,
            @AuthenticationPrincipal CustomUserDetails userDetails,
            RedirectAttributes redirectAttributes
    ) {
        StudentProfile student = studentService.getProfileByUser(userDetails.getUser());
        try {
            applicationService.applyForJob(student, jobId);
            redirectAttributes.addFlashAttribute("successMessage", "Application submitted successfully!");
        } catch (DuplicateResourceException | BadRequestException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/jobs/" + jobId;
    }

    @PostMapping("/applications/{applicationId}/withdraw")
    public String withdraw(
            @PathVariable Long applicationId,
            @AuthenticationPrincipal CustomUserDetails userDetails,
            RedirectAttributes redirectAttributes
    ) {
        StudentProfile student = studentService.getProfileByUser(userDetails.getUser());
        try {
            applicationService.withdrawApplication(applicationId, student);
            redirectAttributes.addFlashAttribute("successMessage", "Application withdrawn.");
        } catch (RuntimeException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/student/applications";
    }

    @PostMapping("/jobs/{jobId}/save")
    public String toggleSave(
            @PathVariable Long jobId,
            @RequestParam(defaultValue = "/jobs/") String returnTo,
            @AuthenticationPrincipal CustomUserDetails userDetails,
            RedirectAttributes redirectAttributes
    ) {
        StudentProfile student = studentService.getProfileByUser(userDetails.getUser());
        boolean saved = applicationService.toggleSavedJob(student, jobId);
        redirectAttributes.addFlashAttribute("successMessage",
                saved ? "Job added to your saved list." : "Job removed from your saved list.");
        if ("saved".equals(returnTo)) {
            return "redirect:/student/saved-jobs";
        }
        return "redirect:/jobs/" + jobId;
    }

    @GetMapping("/saved-jobs")
    public String savedJobs(@AuthenticationPrincipal CustomUserDetails userDetails, Model model) {
        StudentProfile student = studentService.getProfileByUser(userDetails.getUser());
        model.addAttribute("savedJobs", applicationService.getSavedJobs(student));
        return "student/saved-jobs";
    }
}
