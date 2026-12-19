package com.smarthire.dto;

import java.util.List;
import java.util.Map;

public class RecommendationRequest {
    private Map<String, Object> student;
    private List<Map<String, Object>> jobs;

    public RecommendationRequest() {
    }

    public RecommendationRequest(Map<String, Object> student, List<Map<String, Object>> jobs) {
        this.student = student;
        this.jobs = jobs;
    }

    public Map<String, Object> getStudent() {
        return student;
    }

    public void setStudent(Map<String, Object> student) {
        this.student = student;
    }

    public List<Map<String, Object>> getJobs() {
        return jobs;
    }

    public void setJobs(List<Map<String, Object>> jobs) {
        this.jobs = jobs;
    }
}
