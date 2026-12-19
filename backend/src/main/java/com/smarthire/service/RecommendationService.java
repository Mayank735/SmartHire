package com.smarthire.service;

import com.smarthire.dto.RecommendationRequest;
import com.smarthire.dto.RecommendationResponse;
import com.smarthire.entity.Job;
import com.smarthire.entity.RecommendationHistory;
import com.smarthire.entity.Skill;
import com.smarthire.entity.StudentProfile;
import com.smarthire.repository.RecommendationHistoryRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestClient;

import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * Integrates Spring Boot with the Python Flask ML Recommendation Service
 * via RestClient. Provides a deterministic Java fallback engine if the
 * Python service is temporarily unavailable.
 */
@Service
public class RecommendationService {

    private static final Logger log = LoggerFactory.getLogger(RecommendationService.class);

    private static final double WEIGHT_SKILL = 0.50;
    private static final double WEIGHT_TEXT = 0.30;
    private static final double WEIGHT_LOCATION = 0.10;
    private static final double WEIGHT_EXPERIENCE = 0.10;

    private static final Set<String> STOP_WORDS = Set.of(
            "a", "an", "and", "are", "as", "at", "be", "by", "for", "from", "in",
            "is", "it", "of", "on", "or", "that", "the", "this", "to", "with", "we", "you"
    );

    private final RestClient mlRestClient;
    private final RecommendationHistoryRepository historyRepository;

    public RecommendationService(RestClient mlRestClient, RecommendationHistoryRepository historyRepository) {
        this.mlRestClient = mlRestClient;
        this.historyRepository = historyRepository;
    }

    public List<RecommendationResponse> getRecommendations(StudentProfile student, List<Job> jobs) {
        return getRecommendations(student, jobs, false);
    }

    @Transactional
    public List<RecommendationResponse> getRecommendations(StudentProfile student, List<Job> jobs, boolean persistHistory) {
        if (jobs == null || jobs.isEmpty()) {
            return List.of();
        }

        Map<Long, Job> jobMap = jobs.stream().collect(Collectors.toMap(Job::getId, j -> j));
        List<RecommendationResponse> responses;

        try {
            responses = callPythonMlService(student, jobs, jobMap);
        } catch (Exception ex) {
            log.warn("Python ML service unavailable ({}). Falling back to Java scoring engine.", ex.getMessage());
            responses = jobs.stream()
                    .map(job -> calculateFallbackScore(student, job))
                    .sorted(Comparator.comparingDouble(RecommendationResponse::getFinalMatchScore).reversed())
                    .collect(Collectors.toList());
        }

        if (persistHistory && student.getId() != null) {
            persistTopHistory(student, responses, jobMap);
        }

        return responses;
    }

    public RecommendationResponse getRecommendationForJob(StudentProfile student, Job job) {
        List<RecommendationResponse> list = getRecommendations(student, List.of(job), false);
        return list.isEmpty() ? calculateFallbackScore(student, job) : list.get(0);
    }

    @SuppressWarnings("unchecked")
    private List<RecommendationResponse> callPythonMlService(
            StudentProfile student,
            List<Job> jobs,
            Map<Long, Job> jobMap
    ) {
        Map<String, Object> studentPayload = new HashMap<>();
        studentPayload.put("skills", student.getSkills().stream().map(Skill::getSkillName).toList());
        studentPayload.put("preferredRoles", nullSafe(student.getPreferredRoles()));
        studentPayload.put("education", buildEducationString(student));
        studentPayload.put("location", nullSafe(student.getLocation()));
        studentPayload.put("experienceYears", student.getExperienceYears() == null ? 0.0 : student.getExperienceYears());
        studentPayload.put("bio", nullSafe(student.getBio()));

        List<Map<String, Object>> jobPayloads = new ArrayList<>();
        for (Job job : jobs) {
            Map<String, Object> jp = new HashMap<>();
            jp.put("id", job.getId());
            jp.put("title", nullSafe(job.getTitle()));
            jp.put("companyName", nullSafe(job.getCompanyName()));
            jp.put("description", nullSafe(job.getDescription()));
            jp.put("requiredSkills", nullSafe(job.getRequiredSkills()));
            jp.put("location", nullSafe(job.getLocation()));
            jp.put("experienceRequired", nullSafe(job.getExperienceRequired()));
            jobPayloads.add(jp);
        }

        RecommendationRequest request = new RecommendationRequest(studentPayload, jobPayloads);
        Map<String, Object> rawResponse = mlRestClient.post()
                .uri("/recommend")
                .contentType(MediaType.APPLICATION_JSON)
                .body(request)
                .retrieve()
                .body(new ParameterizedTypeReference<>() {});

        if (rawResponse == null || !rawResponse.containsKey("recommendations")) {
            throw new IllegalStateException("Malformed response from ML service");
        }

        List<Map<String, Object>> recs = (List<Map<String, Object>>) rawResponse.get("recommendations");
        List<RecommendationResponse> results = new ArrayList<>();
        for (Map<String, Object> item : recs) {
            Long jobId = toLong(item.get("jobId"));
            Job job = jobMap.get(jobId);
            if (job == null) continue;

            RecommendationResponse rr = new RecommendationResponse();
            populateJobFields(rr, job);
            rr.setFinalMatchScore(toDouble(item.get("finalMatchScore")));
            rr.setSkillMatchScore(toDouble(item.get("skillMatchScore")));
            rr.setTfidfSimilarityScore(toDouble(item.get("tfidfSimilarityScore")));
            rr.setLocationScore(toDouble(item.get("locationScore")));
            rr.setExperienceScore(toDouble(item.get("experienceScore")));
            rr.setMatchCategory(String.valueOf(item.getOrDefault("matchCategory", categorizeScore(rr.getFinalMatchScore()))));
            rr.setMatchedSkills(toStringList(item.get("matchedSkills")));
            rr.setMissingSkills(toStringList(item.get("missingSkills")));
            rr.setExplanation(String.valueOf(item.getOrDefault("explanation", "")));
            rr.setScoringEngine("Python ML (TF-IDF + Cosine)");
            results.add(rr);
        }
        return results;
    }

    /**
     * Deterministic Java fallback implementing the same weighted formula
     * so SmartHire stays fully functional even when Flask is offline.
     */
    public RecommendationResponse calculateFallbackScore(StudentProfile student, Job job) {
        List<String> studentSkills = student.getSkills() == null ? List.of() :
                student.getSkills().stream().map(Skill::getSkillName).toList();
        List<String> requiredSkills = parseSkills(job.getRequiredSkills());

        boolean isColdStart = studentSkills.isEmpty()
                && nullSafe(student.getPreferredRoles()).isBlank()
                && nullSafe(student.getBio()).isBlank();

        // 1. Skill Match
        Set<String> studentSkillLower = studentSkills.stream()
                .map(s -> s.trim().toLowerCase())
                .collect(Collectors.toSet());
        List<String> matched = new ArrayList<>();
        List<String> missing = new ArrayList<>();
        for (String req : requiredSkills) {
            if (studentSkillLower.contains(req.toLowerCase())) {
                matched.add(req);
            } else {
                missing.add(req);
            }
        }
        double skillScore = requiredSkills.isEmpty() ? 50.0 :
                round2((matched.size() * 100.0) / requiredSkills.size());

        // 2. Text Similarity (token cosine fallback)
        String studentDoc = String.join(" ",
                String.join(" ", studentSkills),
                nullSafe(student.getPreferredRoles()),
                buildEducationString(student),
                nullSafe(student.getBio())
        );
        String jobDoc = String.join(" ",
                nullSafe(job.getTitle()),
                nullSafe(job.getRequiredSkills()),
                nullSafe(job.getDescription())
        );
        double textScore = round2(computeTokenCosineSimilarity(studentDoc, jobDoc) * 100.0);

        // 3. Location Match
        double locationScore = computeLocationScore(student.getLocation(), job.getLocation());

        // 4. Experience Compatibility
        double expYears = student.getExperienceYears() == null ? 0.0 : student.getExperienceYears();
        double experienceScore = computeExperienceScore(expYears, job.getExperienceRequired());

        double finalScore = isColdStart
                ? round2(clamp(0.50 * 40.0 + 0.30 * 25.0 + 0.10 * locationScore + 0.10 * experienceScore))
                : round2(clamp(
                WEIGHT_SKILL * skillScore
                        + WEIGHT_TEXT * textScore
                        + WEIGHT_LOCATION * locationScore
                        + WEIGHT_EXPERIENCE * experienceScore
        ));

        RecommendationResponse rr = new RecommendationResponse();
        populateJobFields(rr, job);
        rr.setFinalMatchScore(finalScore);
        rr.setSkillMatchScore(skillScore);
        rr.setTfidfSimilarityScore(textScore);
        rr.setLocationScore(locationScore);
        rr.setExperienceScore(experienceScore);
        rr.setMatchCategory(categorizeScore(finalScore));
        rr.setMatchedSkills(matched);
        rr.setMissingSkills(missing);
        rr.setExplanation(buildExplanation(matched, missing, textScore, locationScore, experienceScore, isColdStart, job.getLocation()));
        rr.setScoringEngine("Java Fallback Engine");
        return rr;
    }

    private void persistTopHistory(StudentProfile student, List<RecommendationResponse> responses, Map<Long, Job> jobMap) {
        List<RecommendationHistory> entries = responses.stream()
                .limit(5)
                .map(rr -> {
                    Job job = jobMap.get(rr.getJobId());
                    String reason = rr.getExplanation();
                    if (reason != null && reason.length() > 495) {
                        reason = reason.substring(0, 492) + "...";
                    }
                    return new RecommendationHistory(student, job, rr.getFinalMatchScore(), reason);
                })
                .toList();
        historyRepository.saveAll(entries);
    }

    private void populateJobFields(RecommendationResponse rr, Job job) {
        rr.setJobId(job.getId());
        rr.setJobTitle(job.getTitle());
        rr.setCompanyName(job.getCompanyName());
        rr.setLocation(job.getLocation());
        rr.setJobType(job.getJobType());
        rr.setSalaryRange(job.getSalaryRange());
        rr.setRequiredSkills(job.getRequiredSkills());
    }

    private double computeTokenCosineSimilarity(String a, String b) {
        Map<String, Integer> freqA = tokenize(a);
        Map<String, Integer> freqB = tokenize(b);
        if (freqA.isEmpty() || freqB.isEmpty()) return 0.0;

        double dot = 0.0;
        for (Map.Entry<String, Integer> entry : freqA.entrySet()) {
            dot += entry.getValue() * freqB.getOrDefault(entry.getKey(), 0);
        }
        double normA = Math.sqrt(freqA.values().stream().mapToDouble(v -> v * v).sum());
        double normB = Math.sqrt(freqB.values().stream().mapToDouble(v -> v * v).sum());
        if (normA == 0.0 || normB == 0.0) return 0.0;
        return Math.max(0.0, Math.min(1.0, dot / (normA * normB)));
    }

    private Map<String, Integer> tokenize(String text) {
        Map<String, Integer> map = new HashMap<>();
        if (text == null || text.isBlank()) return map;
        String cleaned = text.toLowerCase().replaceAll("[^a-z0-9+#.\\s]", " ");
        for (String tok : cleaned.split("\\s+")) {
            if (tok.length() >= 2 && !STOP_WORDS.contains(tok)) {
                map.merge(tok, 1, Integer::sum);
            }
        }
        return map;
    }

    private double computeLocationScore(String studentLoc, String jobLoc) {
        String j = nullSafe(jobLoc).toLowerCase();
        String s = nullSafe(studentLoc).toLowerCase();
        if (j.isBlank()) return 60.0;
        if (j.contains("remote") || j.contains("work from home") || j.contains("wfh")) return 100.0;
        if (s.isBlank()) return 60.0;
        for (String pref : s.split("[,;/|]+")) {
            String p = pref.trim();
            if (!p.isEmpty() && (p.equals(j) || j.contains(p) || p.contains(j))) {
                return 100.0;
            }
        }
        return j.contains("hybrid") ? 50.0 : 30.0;
    }

    private double computeExperienceScore(double studentYears, String requiredExp) {
        String low = nullSafe(requiredExp).toLowerCase();
        double reqYears = 0.0;
        if (!low.isBlank() && !low.contains("fresher") && !low.contains("intern") && !low.contains("entry") && !low.contains("0-")) {
            Matcher m = Pattern.compile("(\\d+(?:\\.\\d+)?)").matcher(low);
            if (m.find()) {
                reqYears = Double.parseDouble(m.group(1));
            }
        }
        if (reqYears <= 0.0 || studentYears >= reqYears) return 100.0;
        double gap = reqYears - studentYears;
        if (gap <= 1.0) return 75.0;
        if (gap <= 2.0) return 50.0;
        return 25.0;
    }

    public static String categorizeScore(double score) {
        if (score >= 80.0) return "Excellent Match";
        if (score >= 60.0) return "Good Match";
        if (score >= 40.0) return "Moderate Match";
        return "Low Match";
    }

    private String buildExplanation(
            List<String> matched,
            List<String> missing,
            double textScore,
            double locationScore,
            double experienceScore,
            boolean isColdStart,
            String jobLocation
    ) {
        List<String> reasons = new ArrayList<>();
        if (isColdStart) {
            reasons.add("Complete your profile with technical skills to receive more personalized recommendations.");
        }
        if (!matched.isEmpty()) {
            String top = matched.stream().limit(4).collect(Collectors.joining(", "));
            reasons.add("Matches your " + top + " skills.");
        } else if (!missing.isEmpty()) {
            String miss = missing.stream().limit(3).collect(Collectors.joining(", "));
            reasons.add("Consider learning " + miss + " to strengthen your fit.");
        }
        if (textScore >= 60.0) {
            reasons.add("Job description is highly relevant to your profile.");
        }
        if (locationScore >= 100.0) {
            reasons.add("Preferred location matches " + nullSafe(jobLocation) + ".");
        }
        if (experienceScore >= 100.0) {
            reasons.add("Experience level is compatible with this role.");
        }
        return String.join(" ", reasons);
    }

    private List<String> parseSkills(String raw) {
        if (raw == null || raw.isBlank()) return List.of();
        return Arrays.stream(raw.split("[,;|]+"))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .distinct()
                .collect(Collectors.toList());
    }

    private String buildEducationString(StudentProfile student) {
        return String.join(" ", nullSafe(student.getDegree()), nullSafe(student.getBranch())).trim();
    }

    private String nullSafe(String s) {
        return s == null ? "" : s;
    }

    private double clamp(double val) {
        return Math.max(0.0, Math.min(100.0, val));
    }

    private double round2(double val) {
        return Math.round(val * 100.0) / 100.0;
    }

    private Long toLong(Object obj) {
        if (obj instanceof Number n) return n.longValue();
        return Long.parseLong(String.valueOf(obj));
    }

    private double toDouble(Object obj) {
        if (obj instanceof Number n) return n.doubleValue();
        try {
            return Double.parseDouble(String.valueOf(obj));
        } catch (Exception e) {
            return 0.0;
        }
    }

    @SuppressWarnings("unchecked")
    private List<String> toStringList(Object obj) {
        if (obj instanceof List<?> list) {
            return list.stream().map(String::valueOf).toList();
        }
        return List.of();
    }
}
