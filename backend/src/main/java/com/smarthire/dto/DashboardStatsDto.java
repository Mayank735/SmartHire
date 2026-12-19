package com.smarthire.dto;

import java.util.Map;

public class DashboardStatsDto {
    private long totalUsers;
    private long totalStudents;
    private long totalRecruiters;
    private long totalJobs;
    private long activeJobs;
    private long totalApplications;
    private Map<String, Long> applicationStatusCounts;
    private Map<String, Long> jobApplicantCounts;

    public DashboardStatsDto() {
    }

    public long getTotalUsers() {
        return totalUsers;
    }

    public void setTotalUsers(long totalUsers) {
        this.totalUsers = totalUsers;
    }

    public long getTotalStudents() {
        return totalStudents;
    }

    public void setTotalStudents(long totalStudents) {
        this.totalStudents = totalStudents;
    }

    public long getTotalRecruiters() {
        return totalRecruiters;
    }

    public void setTotalRecruiters(long totalRecruiters) {
        this.totalRecruiters = totalRecruiters;
    }

    public long getTotalJobs() {
        return totalJobs;
    }

    public void setTotalJobs(long totalJobs) {
        this.totalJobs = totalJobs;
    }

    public long getActiveJobs() {
        return activeJobs;
    }

    public void setActiveJobs(long activeJobs) {
        this.activeJobs = activeJobs;
    }

    public long getTotalApplications() {
        return totalApplications;
    }

    public void setTotalApplications(long totalApplications) {
        this.totalApplications = totalApplications;
    }

    public Map<String, Long> getApplicationStatusCounts() {
        return applicationStatusCounts;
    }

    public void setApplicationStatusCounts(Map<String, Long> applicationStatusCounts) {
        this.applicationStatusCounts = applicationStatusCounts;
    }

    public Map<String, Long> getJobApplicantCounts() {
        return jobApplicantCounts;
    }

    public void setJobApplicantCounts(Map<String, Long> jobApplicantCounts) {
        this.jobApplicantCounts = jobApplicantCounts;
    }
}
