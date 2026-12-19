package com.smarthire.service;

import com.smarthire.dto.RegisterRequest;
import com.smarthire.entity.Role;
import com.smarthire.entity.User;
import com.smarthire.exception.BadRequestException;
import com.smarthire.exception.DuplicateResourceException;
import com.smarthire.repository.RecruiterProfileRepository;
import com.smarthire.repository.StudentProfileRepository;
import com.smarthire.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock private UserRepository userRepository;
    @Mock private StudentProfileRepository studentProfileRepository;
    @Mock private RecruiterProfileRepository recruiterProfileRepository;
    @Mock private PasswordEncoder passwordEncoder;

    @InjectMocks private AuthService authService;

    @Test
    void registerStudent_hashesPasswordAndCreatesProfile() {
        RegisterRequest req = new RegisterRequest();
        req.setFullName("Aarav Mehta");
        req.setEmail("aarav@example.com");
        req.setPassword("PlainPass123");
        req.setRole(Role.STUDENT);

        when(userRepository.existsByEmailIgnoreCase("aarav@example.com")).thenReturn(false);
        when(passwordEncoder.encode("PlainPass123")).thenReturn("$2a$10$hashed");
        when(userRepository.save(any(User.class))).thenAnswer(inv -> {
            User u = inv.getArgument(0);
            u.setId(1L);
            return u;
        });

        User saved = authService.register(req);

        assertEquals("$2a$10$hashed", saved.getPassword());
        assertEquals(Role.STUDENT, saved.getRole());
        verify(studentProfileRepository, times(1)).save(any());
        verify(recruiterProfileRepository, never()).save(any());
    }

    @Test
    void register_duplicateEmailThrowsConflict() {
        RegisterRequest req = new RegisterRequest();
        req.setFullName("Test User");
        req.setEmail("dup@example.com");
        req.setPassword("secret123");
        req.setRole(Role.STUDENT);

        when(userRepository.existsByEmailIgnoreCase("dup@example.com")).thenReturn(true);

        assertThrows(DuplicateResourceException.class, () -> authService.register(req));
        verify(userRepository, never()).save(any());
    }

    @Test
    void register_adminRoleBlocked() {
        RegisterRequest req = new RegisterRequest();
        req.setFullName("Evil Admin");
        req.setEmail("admin2@example.com");
        req.setPassword("secret123");
        req.setRole(Role.ADMIN);

        when(userRepository.existsByEmailIgnoreCase("admin2@example.com")).thenReturn(false);

        assertThrows(BadRequestException.class, () -> authService.register(req));
    }

    @Test
    void registerRecruiter_requiresCompanyName() {
        RegisterRequest req = new RegisterRequest();
        req.setFullName("HR User");
        req.setEmail("hr@example.com");
        req.setPassword("secret123");
        req.setRole(Role.RECRUITER);
        req.setCompanyName("");

        when(userRepository.existsByEmailIgnoreCase("hr@example.com")).thenReturn(false);

        assertThrows(BadRequestException.class, () -> authService.register(req));
    }
}
