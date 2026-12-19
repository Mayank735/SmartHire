package com.smarthire.controller;

import com.smarthire.dto.JobDto;
import com.smarthire.dto.RecommendationResponse;
import com.smarthire.entity.Job;
import com.smarthire.entity.Role;
import com.smarthire.entity.StudentProfile;
import com.smarthire.security.CustomUserDetails;
import com.smarthire.service.ApplicationService;
import com.smarthire.service.JobService;
import com.smarthire.service.RecommendationService;
import com.smarthire.service.StudentService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.*;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/jobs")
public class JobViewController {

    private final JobService jobService;
    private final StudentService studentService;
    private final RecommendationService recommendationService;
    private final ApplicationService applicationService;

    public JobViewController(
            JobService jobService,
            StudentService studentService,
            RecommendationService recommendationService,
            ApplicationService applicationService
    ) {
        this.jobService = jobService;
        this.studentService = studentService;
        this.recommendationService = recommendationService;
        this.applicationService = applicationService;
    }

    @GetMapping
    public String listJobs(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String skill,
            @RequestParam(required = false) String location,
            @RequestParam(required = false) String company,
            @RequestParam(required = false) String jobType,
            @RequestParam(defaultValue = "newest") String sort,
            @AuthenticationPrincipal CustomUserDetails userDetails,
            Model model
    ) {
        List<Job> jobs = jobService.searchActiveJobs(keyword, skill, location, company, jobType);
        Map<Long, RecommendationResponse> scoreMap = new HashMap<>();

        if (userDetails != null && userDetails.getRole() == Role.STUDENT) {
            StudentProfile student = studentService.getProfileByUser(userDetails.getUser());
            List<RecommendationResponse> recs = recommendationService.getRecommendations(student, jobs, false);
            scoreMap = recs.stream().collect(Collectors.toMap(RecommendationResponse::getJobId, r -> r));
        }

        List<JobDto> jobDtos = new ArrayList<>();
        for (Job job : jobs) {
            JobDto dto = JobDto.fromEntity(job);
            RecommendationResponse rec = scoreMap.get(job.getId());
            if (rec != null) {
                dto.setMatchScore(rec.getFinalMatchScore());
                dto.setMatchCategory(rec.getMatchCategory());
            }
            jobDtos.add(dto);
        }

        if ("match".equalsIgnoreCase(sort)) {
            jobDtos.sort(Comparator.comparing(
                    dto -> dto.getMatchScore() == null ? -1.0 : dto.getMatchScore(),
                    Comparator.reverseOrder()
            ));
        }

        model.addAttribute("jobs", jobDtos);
        model.addAttribute("keyword", keyword);
        model.addAttribute("skill", skill);
        model.addAttribute("location", location);
        model.addAttribute("company", company);
        model.addAttribute("jobType", jobType);
        model.addAttribute("sort", sort);
        return "jobs/list";
    }

    @GetMapping("/{id}")
    public String jobDetail(
            @PathVariable Long id,
            @AuthenticationPrincipal CustomUserDetails userDetails,
            Model model
    ) {
        Job job = jobService.getJobById(id);
        model.addAttribute("job", JobDto.fromEntity(job));

        if (userDetails != null && userDetails.getRole() == Role.STUDENT) {
            StudentProfile student = studentService.getProfileByUser(userDetails.getUser());
            RecommendationResponse recommendation = recommendationService.getRecommendationForJob(student, job);
            model.addAttribute("recommendation", recommendation);
            model.addAttribute("hasApplied", applicationService.hasApplied(student, job));
            model.addAttribute("isSaved", applicationService.isJobSaved(student, job));
        }
        return "jobs/detail";
    }
}
