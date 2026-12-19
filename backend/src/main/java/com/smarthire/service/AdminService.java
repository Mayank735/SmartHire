package com.smarthire.service;

import com.smarthire.dto.DashboardStatsDto;
import com.smarthire.entity.Job;
import com.smarthire.entity.JobStatus;
import com.smarthire.entity.Role;
import com.smarthire.entity.User;
import com.smarthire.repository.ApplicationRepository;
import com.smarthire.repository.JobRepository;
import com.smarthire.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class AdminService {

    private final UserRepository userRepository;
    private final JobRepository jobRepository;
    private final ApplicationRepository applicationRepository;
    private final ApplicationService applicationService;

    public AdminService(
            UserRepository userRepository,
            JobRepository jobRepository,
            ApplicationRepository applicationRepository,
            ApplicationService applicationService
    ) {
        this.userRepository = userRepository;
        this.jobRepository = jobRepository;
        this.applicationRepository = applicationRepository;
        this.applicationService = applicationService;
    }

    public DashboardStatsDto getPlatformStats() {
        DashboardStatsDto stats = new DashboardStatsDto();
        stats.setTotalUsers(userRepository.count());
        stats.setTotalStudents(userRepository.countByRole(Role.STUDENT));
        stats.setTotalRecruiters(userRepository.countByRole(Role.RECRUITER));
        stats.setTotalJobs(jobRepository.count());
        stats.setActiveJobs(jobRepository.countByStatus(JobStatus.ACTIVE));
        stats.setTotalApplications(applicationRepository.count());
        stats.setApplicationStatusCounts(applicationService.getOverallStatusCounts());

        Map<String, Long> jobApps = new LinkedHashMap<>();
        for (Job job : jobRepository.findAllByOrderByCreatedAtDesc()) {
            jobApps.put(job.getTitle(), applicationRepository.countByJob(job));
        }
        stats.setJobApplicantCounts(jobApps);
        return stats;
    }

    public List<User> getAllUsers() {
        return userRepository.findAllByOrderByCreatedAtDesc();
    }

    public List<Job> getAllJobs() {
        return jobRepository.findAllByOrderByCreatedAtDesc();
    }
}
