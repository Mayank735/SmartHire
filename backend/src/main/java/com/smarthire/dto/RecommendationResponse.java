package com.smarthire.dto;

import java.util.List;

public class RecommendationResponse {
    private Long jobId;
    private String jobTitle;
    private String companyName;
    private String location;
    private String jobType;
    private String salaryRange;
    private String requiredSkills;
    private double finalMatchScore;
    private double skillMatchScore;
    private double tfidfSimilarityScore;
    private double locationScore;
    private double experienceScore;
    private String matchCategory;
    private List<String> matchedSkills;
    private List<String> missingSkills;
    private String explanation;
    private String scoringEngine = "Python ML (TF-IDF + Cosine)";

    public RecommendationResponse() {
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

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public String getJobType() {
        return jobType;
    }

    public void setJobType(String jobType) {
        this.jobType = jobType;
    }

    public String getSalaryRange() {
        return salaryRange;
    }

    public void setSalaryRange(String salaryRange) {
        this.salaryRange = salaryRange;
    }

    public String getRequiredSkills() {
        return requiredSkills;
    }

    public void setRequiredSkills(String requiredSkills) {
        this.requiredSkills = requiredSkills;
    }

    public double getFinalMatchScore() {
        return finalMatchScore;
    }

    public void setFinalMatchScore(double finalMatchScore) {
        this.finalMatchScore = finalMatchScore;
    }

    public double getSkillMatchScore() {
        return skillMatchScore;
    }

    public void setSkillMatchScore(double skillMatchScore) {
        this.skillMatchScore = skillMatchScore;
    }

    public double getTfidfSimilarityScore() {
        return tfidfSimilarityScore;
    }

    public void setTfidfSimilarityScore(double tfidfSimilarityScore) {
        this.tfidfSimilarityScore = tfidfSimilarityScore;
    }

    public double getLocationScore() {
        return locationScore;
    }

    public void setLocationScore(double locationScore) {
        this.locationScore = locationScore;
    }

    public double getExperienceScore() {
        return experienceScore;
    }

    public void setExperienceScore(double experienceScore) {
        this.experienceScore = experienceScore;
    }

    public String getMatchCategory() {
        return matchCategory;
    }

    public void setMatchCategory(String matchCategory) {
        this.matchCategory = matchCategory;
    }

    public List<String> getMatchedSkills() {
        return matchedSkills;
    }

    public void setMatchedSkills(List<String> matchedSkills) {
        this.matchedSkills = matchedSkills;
    }

    public List<String> getMissingSkills() {
        return missingSkills;
    }

    public void setMissingSkills(List<String> missingSkills) {
        this.missingSkills = missingSkills;
    }

    public String getExplanation() {
        return explanation;
    }

    public void setExplanation(String explanation) {
        this.explanation = explanation;
    }

    public String getScoringEngine() {
        return scoringEngine;
    }

    public void setScoringEngine(String scoringEngine) {
        this.scoringEngine = scoringEngine;
    }
}
