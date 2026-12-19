package com.smarthire.entity;

import jakarta.persistence.*;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "student_profiles", uniqueConstraints = {
        @UniqueConstraint(name = "uk_student_user", columnNames = "user_id")
}, indexes = {
        @Index(name = "idx_student_location", columnList = "location")
})
public class StudentProfile {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "user_id", nullable = false, foreignKey = @ForeignKey(name = "fk_student_user"))
    private User user;

    @Column(length = 180)
    private String college;

    @Column(length = 100)
    private String degree;

    @Column(length = 120)
    private String branch;

    @Column(name = "graduation_year")
    private Integer graduationYear;

    private Double cgpa;

    @Column(length = 120)
    private String location;

    @Column(name = "preferred_roles", length = 255)
    private String preferredRoles;

    @Column(name = "experience_years")
    private Double experienceYears = 0.0;

    @Column(columnDefinition = "TEXT")
    private String bio;

    @Column(name = "resume_path", length = 500)
    private String resumePath;

    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(
            name = "student_skills",
            joinColumns = @JoinColumn(name = "student_id", foreignKey = @ForeignKey(name = "fk_ss_student")),
            inverseJoinColumns = @JoinColumn(name = "skill_id", foreignKey = @ForeignKey(name = "fk_ss_skill"))
    )
    private Set<Skill> skills = new HashSet<>();

    public StudentProfile() {
    }

    public StudentProfile(User user) {
        this.user = user;
        this.experienceYears = 0.0;
    }

    public int calculateCompletionPercentage() {
        int filled = 0;
        int total = 9;
        if (college != null && !college.isBlank()) filled++;
        if (degree != null && !degree.isBlank()) filled++;
        if (branch != null && !branch.isBlank()) filled++;
        if (graduationYear != null) filled++;
        if (cgpa != null) filled++;
        if (location != null && !location.isBlank()) filled++;
        if (bio != null && !bio.isBlank()) filled++;
        if (resumePath != null && !resumePath.isBlank()) filled++;
        if (skills != null && !skills.isEmpty()) filled++;
        return Math.round((filled * 100.0f) / total);
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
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

    public Set<Skill> getSkills() {
        return skills;
    }

    public void setSkills(Set<Skill> skills) {
        this.skills = skills;
    }
}
