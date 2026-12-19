package com.smarthire.service;

import com.smarthire.dto.StudentProfileDto;
import com.smarthire.entity.Skill;
import com.smarthire.entity.StudentProfile;
import com.smarthire.entity.User;
import com.smarthire.exception.ResourceNotFoundException;
import com.smarthire.repository.SkillRepository;
import com.smarthire.repository.StudentProfileRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.*;

@Service
public class StudentService {

    private final StudentProfileRepository studentProfileRepository;
    private final SkillRepository skillRepository;
    private final FileStorageService fileStorageService;

    public StudentService(
            StudentProfileRepository studentProfileRepository,
            SkillRepository skillRepository,
            FileStorageService fileStorageService
    ) {
        this.studentProfileRepository = studentProfileRepository;
        this.skillRepository = skillRepository;
        this.fileStorageService = fileStorageService;
    }

    public StudentProfile getProfileByUser(User user) {
        return studentProfileRepository.findByUser(user)
                .orElseGet(() -> studentProfileRepository.save(new StudentProfile(user)));
    }

    public StudentProfile getProfileById(Long id) {
        return studentProfileRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Student profile not found."));
    }

    public List<String> getAllSkillNames() {
        return skillRepository.findAllByOrderBySkillNameAsc().stream()
                .map(Skill::getSkillName)
                .toList();
    }

    @Transactional
    public StudentProfile updateProfile(User user, StudentProfileDto dto, MultipartFile resumeFile) {
        StudentProfile profile = getProfileByUser(user);

        profile.setCollege(trimToNull(dto.getCollege()));
        profile.setDegree(trimToNull(dto.getDegree()));
        profile.setBranch(trimToNull(dto.getBranch()));
        profile.setGraduationYear(dto.getGraduationYear());
        profile.setCgpa(dto.getCgpa());
        profile.setLocation(trimToNull(dto.getLocation()));
        profile.setPreferredRoles(trimToNull(dto.getPreferredRoles()));
        profile.setExperienceYears(dto.getExperienceYears() == null ? 0.0 : Math.max(0.0, dto.getExperienceYears()));
        profile.setBio(trimToNull(dto.getBio()));

        // Parse skills from either comma-separated text or list
        Set<Skill> resolvedSkills = new HashSet<>();
        List<String> rawSkillNames = new ArrayList<>();
        if (dto.getSkillsText() != null && !dto.getSkillsText().isBlank()) {
            for (String s : dto.getSkillsText().split("[,;]+")) {
                if (!s.isBlank()) rawSkillNames.add(s.trim());
            }
        }
        if (dto.getSkills() != null) {
            for (String s : dto.getSkills()) {
                if (s != null && !s.isBlank()) rawSkillNames.add(s.trim());
            }
        }

        for (String skillName : rawSkillNames) {
            if (skillName.length() > 80) continue;
            Skill skill = skillRepository.findBySkillNameIgnoreCase(skillName)
                    .orElseGet(() -> skillRepository.save(new Skill(skillName)));
            resolvedSkills.add(skill);
        }
        profile.setSkills(resolvedSkills);

        if (resumeFile != null && !resumeFile.isEmpty()) {
            String storedPath = fileStorageService.storeResumePdf(resumeFile, profile.getId());
            profile.setResumePath(storedPath);
        }

        return studentProfileRepository.save(profile);
    }

    private String trimToNull(String value) {
        if (value == null) return null;
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
