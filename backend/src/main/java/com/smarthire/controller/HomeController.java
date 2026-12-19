package com.smarthire.controller;

import com.smarthire.dto.RegisterRequest;
import com.smarthire.entity.Job;
import com.smarthire.entity.Role;
import com.smarthire.exception.BadRequestException;
import com.smarthire.exception.DuplicateResourceException;
import com.smarthire.security.CustomUserDetails;
import com.smarthire.service.AuthService;
import com.smarthire.service.FileStorageService;
import com.smarthire.service.JobService;
import jakarta.validation.Valid;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
public class HomeController {

    private final AuthService authService;
    private final JobService jobService;
    private final FileStorageService fileStorageService;

    public HomeController(
            AuthService authService,
            JobService jobService,
            FileStorageService fileStorageService
    ) {
        this.authService = authService;
        this.jobService = jobService;
        this.fileStorageService = fileStorageService;
    }

    @GetMapping("/")
    public String home(Model model) {
        List<Job> featuredJobs = jobService.getAllActiveJobs().stream().limit(6).toList();
        model.addAttribute("featuredJobs", featuredJobs);
        model.addAttribute("totalActiveJobs", jobService.getAllActiveJobs().size());
        return "index";
    }

    @GetMapping("/login")
    public String loginPage(@AuthenticationPrincipal CustomUserDetails userDetails) {
        if (userDetails != null) {
            return redirectByRole(userDetails.getRole());
        }
        return "login";
    }

    @GetMapping("/dashboard")
    public String dashboardRedirect(@AuthenticationPrincipal CustomUserDetails userDetails) {
        if (userDetails == null) {
            return "redirect:/login";
        }
        return redirectByRole(userDetails.getRole());
    }

    @GetMapping("/register/student")
    public String registerStudentForm(Model model) {
        RegisterRequest req = new RegisterRequest();
        req.setRole(Role.STUDENT);
        model.addAttribute("registerRequest", req);
        return "register-student";
    }

    @PostMapping("/register/student")
    public String registerStudent(
            @Valid @ModelAttribute("registerRequest") RegisterRequest request,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        request.setRole(Role.STUDENT);
        if (bindingResult.hasErrors()) {
            return "register-student";
        }
        try {
            authService.register(request);
            redirectAttributes.addFlashAttribute("successMessage",
                    "Student account created successfully! Please sign in.");
            return "redirect:/login";
        } catch (DuplicateResourceException | BadRequestException ex) {
            model.addAttribute("errorMessage", ex.getMessage());
            return "register-student";
        }
    }

    @GetMapping("/register/recruiter")
    public String registerRecruiterForm(Model model) {
        RegisterRequest req = new RegisterRequest();
        req.setRole(Role.RECRUITER);
        model.addAttribute("registerRequest", req);
        return "register-recruiter";
    }

    @PostMapping("/register/recruiter")
    public String registerRecruiter(
            @Valid @ModelAttribute("registerRequest") RegisterRequest request,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        request.setRole(Role.RECRUITER);
        if (bindingResult.hasErrors()) {
            return "register-recruiter";
        }
        try {
            authService.register(request);
            redirectAttributes.addFlashAttribute("successMessage",
                    "Recruiter account created successfully! Please sign in.");
            return "redirect:/login";
        } catch (DuplicateResourceException | BadRequestException ex) {
            model.addAttribute("errorMessage", ex.getMessage());
            return "register-recruiter";
        }
    }

    @GetMapping("/resumes/{filename:.+}")
    public ResponseEntity<Resource> downloadResume(@PathVariable String filename) {
        Resource resource = fileStorageService.loadResume(filename);
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + resource.getFilename() + "\"")
                .body(resource);
    }

    @GetMapping("/error")
    public String errorPage(@RequestParam(required = false) Integer status, Model model) {
        model.addAttribute("statusCode", status == null ? 500 : status);
        model.addAttribute("message", status != null && status == 403
                ? "You do not have permission to access this page."
                : "Something went wrong while loading this page.");
        return "error";
    }

    private String redirectByRole(Role role) {
        return switch (role) {
            case ADMIN -> "redirect:/admin/dashboard";
            case RECRUITER -> "redirect:/recruiter/dashboard";
            default -> "redirect:/student/dashboard";
        };
    }
}
