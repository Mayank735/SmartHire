package com.smarthire.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "recruiter_profiles", uniqueConstraints = {
        @UniqueConstraint(name = "uk_recruiter_user", columnNames = "user_id")
}, indexes = {
        @Index(name = "idx_recruiter_company", columnList = "company_name")
})
public class RecruiterProfile {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "user_id", nullable = false, foreignKey = @ForeignKey(name = "fk_recruiter_user"))
    private User user;

    @Column(name = "company_name", nullable = false, length = 160)
    private String companyName;

    @Column(name = "company_description", columnDefinition = "TEXT")
    private String companyDescription;

    @Column(length = 255)
    private String website;

    @Column(length = 120)
    private String location;

    public RecruiterProfile() {
    }

    public RecruiterProfile(User user, String companyName) {
        this.user = user;
        this.companyName = companyName;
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
