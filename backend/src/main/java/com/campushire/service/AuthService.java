package com.campushire.service;

import com.campushire.dto.AuthDtos.*;
import com.campushire.model.*;
import com.campushire.repository.*;
import com.campushire.security.JwtService;
import org.springframework.security.authentication.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {
    private final UserRepository users;
    private final StudentProfileRepository students;
    private final CompanyProfileRepository companies;
    private final PasswordEncoder encoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    public AuthService(UserRepository users, StudentProfileRepository students,
                       CompanyProfileRepository companies, PasswordEncoder encoder,
                       AuthenticationManager authenticationManager, JwtService jwtService) {
        this.users = users;
        this.students = students;
        this.companies = companies;
        this.encoder = encoder;
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
    }

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (request.role() == Role.ADMIN) {
            throw new IllegalArgumentException("Admin registration is not allowed");
        }
        String email = request.email().trim().toLowerCase();
        if (users.existsByEmailIgnoreCase(email)) {
            throw new IllegalArgumentException("Email is already registered");
        }

        User user = new User();
        user.setName(request.name().trim());
        user.setEmail(email);
        user.setPassword(encoder.encode(request.password()));
        user.setRole(request.role());
        user = users.save(user);

        if (user.getRole() == Role.STUDENT) {
            StudentProfile profile = new StudentProfile();
            profile.setUser(user);
            students.save(profile);
        } else {
            CompanyProfile profile = new CompanyProfile();
            profile.setUser(user);
            profile.setCompanyName(user.getName());
            companies.save(profile);
        }
        return response(user);
    }

    public AuthResponse login(LoginRequest request) {
        String email = request.email().trim().toLowerCase();
        authenticationManager.authenticate(
            new UsernamePasswordAuthenticationToken(email, request.password())
        );
        User user = users.findByEmailIgnoreCase(email)
            .orElseThrow(() -> new IllegalArgumentException("Invalid credentials"));
        return response(user);
    }

    private AuthResponse response(User user) {
        return new AuthResponse(
            jwtService.generateToken(user),
            user.getId(), user.getName(), user.getEmail(), user.getRole()
        );
    }
}
