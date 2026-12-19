package com.smarthire.controller;

import com.smarthire.dto.ApplicationDto;
import com.smarthire.dto.JobDto;
import com.smarthire.dto.JobRequest;
import com.smarthire.dto.RecruiterProfileDto;
import com.smarthire.entity.Application;
import com.smarthire.entity.ApplicationStatus;
import com.smarthire.entity.Job;
import com.smarthire.entity.RecruiterProfile;
import com.smarthire.repository.ApplicationRepository;
import com.smarthire.security.CustomUserDetails;
import com.smarthire.service.ApplicationService;
import com.smarthire.service.JobService;
import com.smarthire.service.RecruiterService;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/recruiter")
public class RecruiterController {

    private final RecruiterService recruiterService;
    private final JobService jobService;
    private final ApplicationService applicationService;
    private final ApplicationRepository applicationRepository;

    public RecruiterController(
            RecruiterService recruiterService,
            JobService jobService,
            ApplicationService applicationService,
            ApplicationRepository applicationRepository
    ) {
        this.recruiterService = recruiterService;
        this.jobService = jobService;
        this.applicationService = applicationService;
        this.applicationRepository = applicationRepository;
    }

    @GetMapping("/dashboard")
    public String dashboard(@AuthenticationPrincipal CustomUserDetails userDetails, Model model) {
        RecruiterProfile recruiter = recruiterService.getProfileByUser(userDetails.getUser());
        List<Job> myJobs = jobService.getJobsByRecruiter(recruiter);
        List<Application> applications = applicationService.getApplicantsForRecruiter(recruiter);
        Map<String, Long> statusCounts = applicationService.getRecruiterStatusCounts(recruiter);

        Map<String, Long> jobAppCounts = new LinkedHashMap<>();
        for (Job j : myJobs) {
            jobAppCounts.put(j.getTitle(), applicationRepository.countByJob(j));
        }

        model.addAttribute("recruiter", RecruiterProfileDto.fromEntity(recruiter));
        model.addAttribute("totalJobs", myJobs.size());
        model.addAttribute("totalApplications", applications.size());
        model.addAttribute("shortlistedCount", statusCounts.getOrDefault(ApplicationStatus.SHORTLISTED.name(), 0L));
        model.addAttribute("selectedCount", statusCounts.getOrDefault(ApplicationStatus.SELECTED.name(), 0L));
        model.addAttribute("recentApplicants", applications.stream().limit(6).map(ApplicationDto::fromEntity).toList());
        model.addAttribute("statusCounts", statusCounts);
        model.addAttribute("jobAppCounts", jobAppCounts);
        return "recruiter/dashboard";
    }

    @GetMapping("/profile")
    public String profileForm(@AuthenticationPrincipal CustomUserDetails userDetails, Model model) {
        RecruiterProfile recruiter = recruiterService.getProfileByUser(userDetails.getUser());
        model.addAttribute("profile", RecruiterProfileDto.fromEntity(recruiter));
        return "recruiter/profile";
    }

    @PostMapping("/profile")
    public String updateProfile(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @Valid @ModelAttribute("profile") RecruiterProfileDto dto,
            BindingResult bindingResult,
            RedirectAttributes redirectAttributes
    ) {
        if (bindingResult.hasErrors()) {
            return "recruiter/profile";
        }
        recruiterService.updateProfile(userDetails.getUser(), dto);
        redirectAttributes.addFlashAttribute("successMessage", "Company profile updated successfully.");
        return "redirect:/recruiter/profile";
    }

    @GetMapping("/jobs")
    public String manageJobs(@AuthenticationPrincipal CustomUserDetails userDetails, Model model) {
        RecruiterProfile recruiter = recruiterService.getProfileByUser(userDetails.getUser());
        List<JobDto> jobs = jobService.getJobsByRecruiter(recruiter).stream().map(job -> {
            JobDto dto = JobDto.fromEntity(job);
            dto.setApplicantCount(applicationRepository.countByJob(job));
            return dto;
        }).toList();
        model.addAttribute("jobs", jobs);
        return "recruiter/jobs";
    }

    @GetMapping("/jobs/new")
    public String createJobForm(@AuthenticationPrincipal CustomUserDetails userDetails, Model model) {
        RecruiterProfile recruiter = recruiterService.getProfileByUser(userDetails.getUser());
        JobRequest req = new JobRequest();
        req.setCompanyName(recruiter.getCompanyName());
        req.setLocation(recruiter.getLocation());
        model.addAttribute("jobRequest", req);
        model.addAttribute("isEdit", false);
        return "recruiter/job-form";
    }

    @PostMapping("/jobs/new")
    public String createJob(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @Valid @ModelAttribute("jobRequest") JobRequest request,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("isEdit", false);
            return "recruiter/job-form";
        }
        RecruiterProfile recruiter = recruiterService.getProfileByUser(userDetails.getUser());
        jobService.createJob(recruiter, request);
        redirectAttributes.addFlashAttribute("successMessage", "Job posting published successfully!");
        return "redirect:/recruiter/jobs";
    }

    @GetMapping("/jobs/{id}/edit")
    public String editJobForm(
            @PathVariable Long id,
            @AuthenticationPrincipal CustomUserDetails userDetails,
            Model model
    ) {
        RecruiterProfile recruiter = recruiterService.getProfileByUser(userDetails.getUser());
        Job job = jobService.getJobById(id);
        jobService.verifyOwnership(job, recruiter);

        JobRequest req = new JobRequest();
        req.setTitle(job.getTitle());
        req.setCompanyName(job.getCompanyName());
        req.setDescription(job.getDescription());
        req.setRequiredSkills(job.getRequiredSkills());
        req.setLocation(job.getLocation());
        req.setJobType(job.getJobType());
        req.setSalaryRange(job.getSalaryRange());
        req.setExperienceRequired(job.getExperienceRequired());
        req.setApplicationDeadline(job.getApplicationDeadline());
        req.setStatus(job.getStatus());

        model.addAttribute("jobId", id);
        model.addAttribute("jobRequest", req);
        model.addAttribute("isEdit", true);
        return "recruiter/job-form";
    }

    @PostMapping("/jobs/{id}/edit")
    public String updateJob(
            @PathVariable Long id,
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @Valid @ModelAttribute("jobRequest") JobRequest request,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("jobId", id);
            model.addAttribute("isEdit", true);
            return "recruiter/job-form";
        }
        RecruiterProfile recruiter = recruiterService.getProfileByUser(userDetails.getUser());
        jobService.updateJob(id, recruiter, request);
        redirectAttributes.addFlashAttribute("successMessage", "Job posting updated successfully.");
        return "redirect:/recruiter/jobs";
    }

    @PostMapping("/jobs/{id}/toggle-status")
    public String toggleJobStatus(
            @PathVariable Long id,
            @AuthenticationPrincipal CustomUserDetails userDetails,
            RedirectAttributes redirectAttributes
    ) {
        RecruiterProfile recruiter = recruiterService.getProfileByUser(userDetails.getUser());
        jobService.toggleJobStatus(id, recruiter);
        redirectAttributes.addFlashAttribute("successMessage", "Job status updated.");
        return "redirect:/recruiter/jobs";
    }

    @PostMapping("/jobs/{id}/delete")
    public String deleteJob(
            @PathVariable Long id,
            @AuthenticationPrincipal CustomUserDetails userDetails,
            RedirectAttributes redirectAttributes
    ) {
        RecruiterProfile recruiter = recruiterService.getProfileByUser(userDetails.getUser());
        jobService.deleteJob(id, recruiter);
        redirectAttributes.addFlashAttribute("successMessage", "Job posting deleted.");
        return "redirect:/recruiter/jobs";
    }

    @GetMapping("/applicants")
    public String applicants(
            @RequestParam(required = false) Long jobId,
            @RequestParam(required = false) ApplicationStatus status,
            @RequestParam(required = false) Double minScore,
            @AuthenticationPrincipal CustomUserDetails userDetails,
            Model model
    ) {
        RecruiterProfile recruiter = recruiterService.getProfileByUser(userDetails.getUser());
        List<Job> myJobs = jobService.getJobsByRecruiter(recruiter);

        List<Application> apps = jobId != null
                ? applicationService.getApplicantsForJob(jobId, recruiter)
                : applicationService.getApplicantsForRecruiter(recruiter);

        List<ApplicationDto> filtered = apps.stream()
                .map(ApplicationDto::fromEntity)
                .filter(a -> status == null || a.getApplicationStatus() == status)
                .filter(a -> minScore == null || (a.getMatchScore() != null && a.getMatchScore() >= minScore))
                .toList();

        model.addAttribute("jobs", myJobs);
        model.addAttribute("selectedJobId", jobId);
        model.addAttribute("selectedStatus", status);
        model.addAttribute("minScore", minScore);
        model.addAttribute("applicants", filtered);
        model.addAttribute("statuses", ApplicationStatus.values());
        return "recruiter/applicants";
    }

    @PostMapping("/applications/{applicationId}/status")
    public String updateApplicationStatus(
            @PathVariable Long applicationId,
            @RequestParam ApplicationStatus status,
            @RequestParam(required = false) Long jobId,
            @AuthenticationPrincipal CustomUserDetails userDetails,
            RedirectAttributes redirectAttributes
    ) {
        RecruiterProfile recruiter = recruiterService.getProfileByUser(userDetails.getUser());
        applicationService.updateApplicationStatus(applicationId, recruiter, status);
        redirectAttributes.addFlashAttribute("successMessage", "Candidate status updated to " + status.name() + ".");
        return jobId != null ? "redirect:/recruiter/applicants?jobId=" + jobId : "redirect:/recruiter/applicants";
    }
}
