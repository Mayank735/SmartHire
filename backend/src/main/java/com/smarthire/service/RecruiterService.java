package com.smarthire.service;

import com.smarthire.dto.RecruiterProfileDto;
import com.smarthire.entity.RecruiterProfile;
import com.smarthire.entity.User;
import com.smarthire.repository.RecruiterProfileRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class RecruiterService {

    private final RecruiterProfileRepository recruiterProfileRepository;

    public RecruiterService(RecruiterProfileRepository recruiterProfileRepository) {
        this.recruiterProfileRepository = recruiterProfileRepository;
    }

    public RecruiterProfile getProfileByUser(User user) {
        return recruiterProfileRepository.findByUser(user)
                .orElseGet(() -> recruiterProfileRepository.save(new RecruiterProfile(user, user.getFullName() + " Company")));
    }

    @Transactional
    public RecruiterProfile updateProfile(User user, RecruiterProfileDto dto) {
        RecruiterProfile profile = getProfileByUser(user);
        profile.setCompanyName(dto.getCompanyName().trim());
        profile.setCompanyDescription(dto.getCompanyDescription() == null ? null : dto.getCompanyDescription().trim());
        profile.setWebsite(dto.getWebsite() == null ? null : dto.getWebsite().trim());
        profile.setLocation(dto.getLocation() == null ? null : dto.getLocation().trim());
        return recruiterProfileRepository.save(profile);
    }
}
