package com.creatorly.service;

import com.creatorly.dto.AuthResponse;
import com.creatorly.dto.LoginRequest;
import com.creatorly.dto.RegisterRequest;
import com.creatorly.entity.User;
import com.creatorly.exception.BadRequestException;
import com.creatorly.repository.CreatorProfileRepository;
import com.creatorly.repository.UserRepository;
import com.creatorly.security.CustomUserDetails;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final CreatorProfileRepository creatorProfileRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;

    public AuthService(UserRepository userRepository,
                       CreatorProfileRepository creatorProfileRepository,
                       PasswordEncoder passwordEncoder,
                       AuthenticationManager authenticationManager) {
        this.userRepository = userRepository;
        this.creatorProfileRepository = creatorProfileRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
    }

    @Transactional
    public AuthResponse register(RegisterRequest req, HttpServletRequest httpRequest) {
        if (!req.getPassword().equals(req.getConfirmPassword())) {
            throw new BadRequestException("Password and Confirm Password do not match.");
        }
        if (userRepository.existsByUsernameIgnoreCase(req.getUsername().trim())) {
            throw new BadRequestException("Username '" + req.getUsername() + "' is already taken.");
        }
        if (userRepository.existsByEmailIgnoreCase(req.getEmail().trim())) {
            throw new BadRequestException("An account with this email already exists.");
        }

        User user = new User();
        user.setFullName(req.getFullName().trim());
        user.setUsername(req.getUsername().trim().toLowerCase());
        user.setEmail(req.getEmail().trim().toLowerCase());
        user.setPassword(passwordEncoder.encode(req.getPassword()));
        user.setRole("ROLE_CREATOR");
        User saved = userRepository.save(user);

        authenticateSession(saved.getUsername(), req.getPassword(), httpRequest);
        return new AuthResponse(saved.getId(), saved.getFullName(), saved.getUsername(), saved.getEmail(), false,
                "Registration successful! Let's set up your creator profile.");
    }

    public AuthResponse login(LoginRequest req, HttpServletRequest httpRequest) {
        Authentication auth = authenticateSession(req.getIdentifier().trim(), req.getPassword(), httpRequest);
        CustomUserDetails principal = (CustomUserDetails) auth.getPrincipal();
        User user = userRepository.findById(principal.getId())
                .orElseThrow(() -> new BadRequestException("User account not found."));
        boolean hasProfile = creatorProfileRepository.findByUserId(user.getId()).isPresent();
        return new AuthResponse(user.getId(), user.getFullName(), user.getUsername(), user.getEmail(), hasProfile,
                "Welcome back, " + user.getFullName() + "!");
    }

    public void logout(HttpServletRequest httpRequest) {
        SecurityContextHolder.clearContext();
        HttpSession session = httpRequest.getSession(false);
        if (session != null) {
            session.invalidate();
        }
    }

    public AuthResponse getCurrentUserInfo(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new BadRequestException("User not found."));
        boolean hasProfile = creatorProfileRepository.findByUserId(user.getId()).isPresent();
        return new AuthResponse(user.getId(), user.getFullName(), user.getUsername(), user.getEmail(), hasProfile, "Authenticated");
    }

    private Authentication authenticateSession(String identifier, String rawPassword, HttpServletRequest httpRequest) {
        Authentication auth = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(identifier, rawPassword)
        );
        SecurityContext context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(auth);
        SecurityContextHolder.setContext(context);
        HttpSession session = httpRequest.getSession(true);
        session.setAttribute(HttpSessionSecurityContextRepository.SPRING_SECURITY_CONTEXT_KEY, context);
        return auth;
    }
}
