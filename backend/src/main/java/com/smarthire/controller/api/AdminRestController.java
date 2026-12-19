package com.smarthire.controller.api;

import com.smarthire.dto.ApiResponse;
import com.smarthire.dto.DashboardStatsDto;
import com.smarthire.dto.JobDto;
import com.smarthire.dto.UserDto;
import com.smarthire.service.AdminService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
public class AdminRestController {

    private final AdminService adminService;

    public AdminRestController(AdminService adminService) {
        this.adminService = adminService;
    }

    @GetMapping("/dashboard")
    public ResponseEntity<ApiResponse<DashboardStatsDto>> dashboard() {
        return ResponseEntity.ok(ApiResponse.ok(adminService.getPlatformStats()));
    }

    @GetMapping("/users")
    public ResponseEntity<ApiResponse<List<UserDto>>> users() {
        List<UserDto> list = adminService.getAllUsers().stream()
                .map(UserDto::fromEntity)
                .toList();
        return ResponseEntity.ok(ApiResponse.ok(list));
    }

    @GetMapping("/jobs")
    public ResponseEntity<ApiResponse<List<JobDto>>> jobs() {
        List<JobDto> list = adminService.getAllJobs().stream()
                .map(JobDto::fromEntity)
                .toList();
        return ResponseEntity.ok(ApiResponse.ok(list));
    }
}
