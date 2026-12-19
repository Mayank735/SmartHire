package com.smarthire.dto;

import com.smarthire.entity.Application;
import com.smarthire.entity.ApplicationStatus;
import com.smarthire.entity.Skill;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

public class ApplicationDto {
    private Long id;
    private Long jobId;
    private String jobTitle;
    private String companyName;
    private String jobLocation;
    private String jobType;
    private Long studentId;
    private String studentName;
    private String studentEmail;
    private String college;
    private String degree;
    private String branch;
    private Double cgpa;
    private List<String> skills;
    private String resumePath;
    private LocalDateTime applicationDate;
    private ApplicationStatus applicationStatus;
    private Double matchScore;

    public ApplicationDto() {
    }

    public static ApplicationDto fromEntity(Application app) {
        ApplicationDto dto = new ApplicationDto();
        dto.setId(app.getId());
        if (app.getJob() != null) {
            dto.setJobId(app.getJob().getId());
            dto.setJobTitle(app.getJob().getTitle());
            dto.setCompanyName(app.getJob().getCompanyName());
            dto.setJobLocation(app.getJob().getLocation());
            dto.setJobType(app.getJob().getJobType());
        }
        if (app.getStudent() != null) {
            dto.setStudentId(app.getStudent().getId());
            if (app.getStudent().getUser() != null) {
                dto.setStudentName(app.getStudent().getUser().getFullName());
                dto.setStudentEmail(app.getStudent().getUser().getEmail());
            }
            dto.setCollege(app.getStudent().getCollege());
            dto.setDegree(app.getStudent().getDegree());
            dto.setBranch(app.getStudent().getBranch());
            dto.setCgpa(app.getStudent().getCgpa());
            dto.setResumePath(app.getStudent().getResumePath());
            dto.setSkills(app.getStudent().getSkills().stream()
                    .map(Skill::getSkillName)
                    .sorted(String::compareToIgnoreCase)
                    .collect(Collectors.toList()));
        }
        dto.setApplicationDate(app.getApplicationDate());
        dto.setApplicationStatus(app.getApplicationStatus());
        dto.setMatchScore(app.getMatchScore() == null ? 0.0 : app.getMatchScore());
        return dto;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getJobId() {
        return jobId;
    }

    public void setJobId(Long jobId) {
        this.jobId = jobId;
    }

    public String getJobTitle() {
        return jobTitle;
    }

    public void setJobTitle(String jobTitle) {
        this.jobTitle = jobTitle;
    }

    public String getCompanyName() {
        return companyName;
    }

    public void setCompanyName(String companyName) {
        this.companyName = companyName;
    }

    public String getJobLocation() {
        return jobLocation;
    }

    public void setJobLocation(String jobLocation) {
        this.jobLocation = jobLocation;
    }

    public String getJobType() {
        return jobType;
    }

    public void setJobType(String jobType) {
        this.jobType = jobType;
    }

    public Long getStudentId() {
        return studentId;
    }

    public void setStudentId(Long studentId) {
        this.studentId = studentId;
    }

    public String getStudentName() {
        return studentName;
    }

    public void setStudentName(String studentName) {
        this.studentName = studentName;
    }

    public String getStudentEmail() {
        return studentEmail;
    }

    public void setStudentEmail(String studentEmail) {
        this.studentEmail = studentEmail;
    }

    public String getCollege() {
        return college;
    }

    public void setCollege(String college) {
        this.college = college;
    }

    public String getDegree() {
        return degree;
    }

    public void setDegree(String degree) {
        this.degree = degree;
    }

    public String getBranch() {
        return branch;
    }

    public void setBranch(String branch) {
        this.branch = branch;
    }

    public Double getCgpa() {
        return cgpa;
    }

    public void setCgpa(Double cgpa) {
        this.cgpa = cgpa;
    }

    public List<String> getSkills() {
        return skills;
    }

    public void setSkills(List<String> skills) {
        this.skills = skills;
    }

    public String getResumePath() {
        return resumePath;
    }

    public void setResumePath(String resumePath) {
        this.resumePath = resumePath;
    }

    public LocalDateTime getApplicationDate() {
        return applicationDate;
    }

    public void setApplicationDate(LocalDateTime applicationDate) {
        this.applicationDate = applicationDate;
    }

    public ApplicationStatus getApplicationStatus() {
        return applicationStatus;
    }

    public void setApplicationStatus(ApplicationStatus applicationStatus) {
        this.applicationStatus = applicationStatus;
    }

    public Double getMatchScore() {
        return matchScore;
    }

    public void setMatchScore(Double matchScore) {
        this.matchScore = matchScore;
    }
}
