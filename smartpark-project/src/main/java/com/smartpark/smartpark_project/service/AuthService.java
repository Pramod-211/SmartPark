package com.smartpark.smartpark_project.service;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.smartpark.smartpark_project.dto.LoginRequest;
import com.smartpark.smartpark_project.dto.LoginResponse;
import com.smartpark.smartpark_project.dto.RegisterRequest;
import com.smartpark.smartpark_project.dto.UpdateProfileRequest;
import com.smartpark.smartpark_project.dto.UserResponse;
import com.smartpark.smartpark_project.entity.Role;
import com.smartpark.smartpark_project.entity.User;
import com.smartpark.smartpark_project.exception.EmailAlreadyExistException;
import com.smartpark.smartpark_project.exception.InvalidCredentialsException;
import com.smartpark.smartpark_project.exception.ResourceNotFoundException;
import com.smartpark.smartpark_project.repository.UserRepository;
import com.smartpark.smartpark_project.security.JwtService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    
    private final JwtService jwtService;

    public UserResponse register(RegisterRequest request) {

        // 1. Check whether email already exists
        if (userRepository.existsByEmail(request.email())) {
            throw new EmailAlreadyExistException("Email already registered");
        }

        // 2. Create User entity
        User user = User.builder()
                .name(request.name())
                .email(request.email())
                .password(passwordEncoder.encode(request.password()))
                .phone(request.phone())
                .role(Role.CUSTOMER)
                .build();

        // 3. Save user
        User savedUser = userRepository.save(user);

        // 4. Return safe response
        return new UserResponse(
                savedUser.getId(),
                savedUser.getName(),
                savedUser.getEmail(),
                savedUser.getPhone(),
                savedUser.getRole().name()
        );
    }
    
    public LoginResponse login(LoginRequest request) {

        User user = userRepository.findByEmail(request.email())
                .orElseThrow(() ->
                        new InvalidCredentialsException("Invalid email or password"));

        if (!passwordEncoder.matches(
                request.password(),
                user.getPassword())) {

            throw new InvalidCredentialsException("Invalid email or password");
        }

        String token = jwtService.generateToken(user.getEmail());

        return new LoginResponse(
                token,
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getRole().name()
        );
    }

public UserResponse getMyProfile(String userEmail) {

    User user = userRepository.findByEmail(userEmail)
            .orElseThrow(() ->
                    new ResourceNotFoundException("User not found"));

    return new UserResponse(
            user.getId(),
            user.getName(),
            user.getEmail(),
            user.getPhone(),
            user.getRole().name()
    );
}

@Transactional
public UserResponse updateMyProfile(
        String userEmail,
        UpdateProfileRequest request) {

    User user = userRepository.findByEmail(userEmail)
            .orElseThrow(() ->
                    new ResourceNotFoundException("User not found"));

    user.setName(request.name());
    user.setPhone(request.phone());

    User updatedUser = userRepository.save(user);

    return new UserResponse(
            updatedUser.getId(),
            updatedUser.getName(),
            updatedUser.getEmail(),
            updatedUser.getPhone(),
            updatedUser.getRole().name()
    );
}


    
    
    
    
    
    
    
}