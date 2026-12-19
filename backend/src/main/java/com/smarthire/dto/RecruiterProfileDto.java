package com.smarthire.dto;

import com.smarthire.entity.RecruiterProfile;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class RecruiterProfileDto {
    private Long id;
    private String fullName;
    private String email;

    @NotBlank(message = "Company name is required.")
    @Size(max = 160)
    private String companyName;

    @Size(max = 2000)
    private String companyDescription;

    @Size(max = 255)
    private String website;

    @Size(max = 120)
    private String location;

    public RecruiterProfileDto() {
    }

    public static RecruiterProfileDto fromEntity(RecruiterProfile profile) {
        RecruiterProfileDto dto = new RecruiterProfileDto();
        dto.setId(profile.getId());
        if (profile.getUser() != null) {
            dto.setFullName(profile.getUser().getFullName());
            dto.setEmail(profile.getUser().getEmail());
        }
        dto.setCompanyName(profile.getCompanyName());
        dto.setCompanyDescription(profile.getCompanyDescription());
        dto.setWebsite(profile.getWebsite());
        dto.setLocation(profile.getLocation());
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

    public String getCompanyName() {
        return companyName;
    }

    public void setCompanyName(String companyName) {
        this.companyName = companyName;
    }

    public String getCompanyDescription() {
        return companyDescription;
    }

    public void setCompanyDescription(String companyDescription) {
        this.companyDescription = companyDescription;
    }

    public String getWebsite() {
        return website;
    }

    public void setWebsite(String website) {
        this.website = website;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }
}
