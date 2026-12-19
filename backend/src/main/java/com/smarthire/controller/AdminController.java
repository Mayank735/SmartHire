package com.smarthire.controller;

import com.smarthire.entity.JobStatus;
import com.smarthire.service.AdminService;
import com.smarthire.service.JobService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin")
public class AdminController {

    private final AdminService adminService;
    private final JobService jobService;

    public AdminController(AdminService adminService, JobService jobService) {
        this.adminService = adminService;
        this.jobService = jobService;
    }

    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        model.addAttribute("stats", adminService.getPlatformStats());
        model.addAttribute("users", adminService.getAllUsers());
        model.addAttribute("jobs", adminService.getAllJobs());
        return "admin/dashboard";
    }

    @PostMapping("/jobs/{id}/status")
    public String updateJobStatus(
            @PathVariable Long id,
            @RequestParam JobStatus status,
            RedirectAttributes redirectAttributes
    ) {
        jobService.setJobStatusByAdmin(id, status);
        redirectAttributes.addFlashAttribute("successMessage", "Job status updated to " + status.name() + ".");
        return "redirect:/admin/dashboard";
    }
}
