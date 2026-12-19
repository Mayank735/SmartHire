package com.smarthire.service;

import com.smarthire.dto.RecommendationResponse;
import com.smarthire.entity.Job;
import com.smarthire.entity.Skill;
import com.smarthire.entity.StudentProfile;
import com.smarthire.repository.RecommendationHistoryRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.client.RestClient;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class RecommendationServiceTest {

    @Mock private RestClient mlRestClient;
    @Mock private RecommendationHistoryRepository historyRepository;

    @InjectMocks private RecommendationService recommendationService;

    @Test
    void fallbackScore_computesExpectedWeightedBreakdown() {
        StudentProfile student = new StudentProfile();
        student.setLocation("Bengaluru");
        student.setExperienceYears(1.0);
        student.setPreferredRoles("Java Backend Developer");
        student.setSkills(Set.of(new Skill("Java"), new Skill("Python"), new Skill("SQL"), new Skill("Git")));

        Job job = new Job();
        job.setId(1L);
        job.setTitle("Java Backend Developer");
        job.setDescription("Spring Boot REST API with Java, SQL, and MySQL.");
        job.setRequiredSkills("Java, Python, SQL, Spring Boot, MySQL");
        job.setLocation("Bengaluru");
        job.setExperienceRequired("0-2 years");

        RecommendationResponse res = recommendationService.calculateFallbackScore(student, job);

        assertEquals(60.0, res.getSkillMatchScore());
        assertEquals(100.0, res.getLocationScore());
        assertEquals(100.0, res.getExperienceScore());
        assertTrue(res.getFinalMatchScore() >= 0.0 && res.getFinalMatchScore() <= 100.0);
        assertEquals("Java Fallback Engine", res.getScoringEngine());
    }

    @Test
    void categorizeScore_mapsRangesCorrectly() {
        assertEquals("Excellent Match", RecommendationService.categorizeScore(85.0));
        assertEquals("Good Match", RecommendationService.categorizeScore(70.0));
        assertEquals("Moderate Match", RecommendationService.categorizeScore(50.0));
        assertEquals("Low Match", RecommendationService.categorizeScore(30.0));
    }
}
