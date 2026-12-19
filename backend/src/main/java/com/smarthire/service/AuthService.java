package com.smarthire.service;

import com.smarthire.dto.RegisterRequest;
import com.smarthire.entity.RecruiterProfile;
import com.smarthire.entity.Role;
import com.smarthire.entity.StudentProfile;
import com.smarthire.entity.User;
import com.smarthire.exception.BadRequestException;
import com.smarthire.exception.DuplicateResourceException;
import com.smarthire.repository.RecruiterProfileRepository;
import com.smarthire.repository.StudentProfileRepository;
import com.smarthire.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final StudentProfileRepository studentProfileRepository;
    private final RecruiterProfileRepository recruiterProfileRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthService(
            UserRepository userRepository,
            StudentProfileRepository studentProfileRepository,
            RecruiterProfileRepository recruiterProfileRepository,
            PasswordEncoder passwordEncoder
    ) {
        this.userRepository = userRepository;
        this.studentProfileRepository = studentProfileRepository;
        this.recruiterProfileRepository = recruiterProfileRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public User register(RegisterRequest request) {
        String normalizedEmail = request.getEmail().trim().toLowerCase();

        if (userRepository.existsByEmailIgnoreCase(normalizedEmail)) {
            throw new DuplicateResourceException("An account with this email address already exists.");
        }

        // Prevent self-registration as ADMIN
        Role role = request.getRole() == null ? Role.STUDENT : request.getRole();
        if (role == Role.ADMIN) {
            throw new BadRequestException("Admin accounts cannot be created via public registration.");
        }

        if (role == Role.RECRUITER && (request.getCompanyName() == null || request.getCompanyName().isBlank())) {
            throw new BadRequestException("Company name is required for recruiter registration.");
        }

        String encodedPassword = passwordEncoder.encode(request.getPassword());
        User user = new User(request.getFullName().trim(), normalizedEmail, encodedPassword, role);
        user = userRepository.save(user);

        if (role == Role.STUDENT) {
            StudentProfile profile = new StudentProfile(user);
            if (request.getLocation() != null && !request.getLocation().isBlank()) {
                profile.setLocation(request.getLocation().trim());
            }
            studentProfileRepository.save(profile);
        } else if (role == Role.RECRUITER) {
            RecruiterProfile profile = new RecruiterProfile(user, request.getCompanyName().trim());
            if (request.getLocation() != null && !request.getLocation().isBlank()) {
                profile.setLocation(request.getLocation().trim());
            }
            recruiterProfileRepository.save(profile);
        }

        return user;
    }
}
