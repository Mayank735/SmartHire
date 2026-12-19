package com.smarthire.dto;

import com.smarthire.entity.Skill;
import com.smarthire.entity.StudentProfile;
import jakarta.validation.constraints.*;
import java.util.List;
import java.util.stream.Collectors;

public class StudentProfileDto {
    private Long id;
    private String fullName;
    private String email;

    @Size(max = 180)
    private String college;

    @Size(max = 100)
    private String degree;

    @Size(max = 120)
    private String branch;

    @Min(value = 2000, message = "Graduation year must be valid.")
    @Max(value = 2035, message = "Graduation year must be valid.")
    private Integer graduationYear;

    @DecimalMin(value = "0.0", message = "CGPA cannot be negative.")
    @DecimalMax(value = "10.0", message = "CGPA cannot exceed 10.0.")
    private Double cgpa;

    @Size(max = 120)
    private String location;

    @Size(max = 255)
    private String preferredRoles;

    @DecimalMin(value = "0.0", message = "Experience cannot be negative.")
    @DecimalMax(value = "50.0", message = "Experience cannot exceed 50 years.")
    private Double experienceYears;

    @Size(max = 2000)
    private String bio;

    private String resumePath;
    private String skillsText;
    private List<String> skills;
    private int completionPercentage;

    public StudentProfileDto() {
    }

    public static StudentProfileDto fromEntity(StudentProfile profile) {
        StudentProfileDto dto = new StudentProfileDto();
        dto.setId(profile.getId());
        if (profile.getUser() != null) {
            dto.setFullName(profile.getUser().getFullName());
            dto.setEmail(profile.getUser().getEmail());
        }
        dto.setCollege(profile.getCollege());
        dto.setDegree(profile.getDegree());
        dto.setBranch(profile.getBranch());
        dto.setGraduationYear(profile.getGraduationYear());
        dto.setCgpa(profile.getCgpa());
        dto.setLocation(profile.getLocation());
        dto.setPreferredRoles(profile.getPreferredRoles());
        dto.setExperienceYears(profile.getExperienceYears());
        dto.setBio(profile.getBio());
        dto.setResumePath(profile.getResumePath());
        List<String> skillList = profile.getSkills().stream()
                .map(Skill::getSkillName)
                .sorted(String::compareToIgnoreCase)
                .collect(Collectors.toList());
        dto.setSkills(skillList);
        dto.setSkillsText(String.join(", ", skillList));
        dto.setCompletionPercentage(profile.calculateCompletionPercentage());
        return dto;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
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

    public Integer getGraduationYear() {
        return graduationYear;
    }

    public void setGraduationYear(Integer graduationYear) {
        this.graduationYear = graduationYear;
    }

    public Double getCgpa() {
        return cgpa;
    }

    public void setCgpa(Double cgpa) {
        this.cgpa = cgpa;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public String getPreferredRoles() {
        return preferredRoles;
    }

    public void setPreferredRoles(String preferredRoles) {
        this.preferredRoles = preferredRoles;
    }

    public Double getExperienceYears() {
        return experienceYears;
    }

    public void setExperienceYears(Double experienceYears) {
        this.experienceYears = experienceYears;
    }

    public String getBio() {
        return bio;
    }

    public void setBio(String bio) {
        this.bio = bio;
    }

    public String getResumePath() {
        return resumePath;
    }

    public void setResumePath(String resumePath) {
        this.resumePath = resumePath;
    }

    public String getSkillsText() {
        return skillsText;
    }

    public void setSkillsText(String skillsText) {
        this.skillsText = skillsText;
    }

    public List<String> getSkills() {
        return skills;
    }

    public void setSkills(List<String> skills) {
        this.skills = skills;
    }

    public int getCompletionPercentage() {
        return completionPercentage;
    }

    public void setCompletionPercentage(int completionPercentage) {
        this.completionPercentage = completionPercentage;
    }
}
