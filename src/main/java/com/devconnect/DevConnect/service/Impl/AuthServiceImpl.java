package com.devconnect.DevConnect.service.Impl;

import com.devconnect.DevConnect.dto.auth.AuthResponseDTO;
import com.devconnect.DevConnect.dto.auth.LoginRequestDTO;
import com.devconnect.DevConnect.dto.auth.RegisterRequestDTO;
import com.devconnect.DevConnect.exception.EmailAlreadyExistsException;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.User;
import com.devconnect.DevConnect.model.UserRole;
import com.devconnect.DevConnect.repository.UserRepository;
import com.devconnect.DevConnect.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl  implements AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public AuthResponseDTO registerUser(RegisterRequestDTO registerRequest) {
        String normalizedEmail = registerRequest.getEmail().toLowerCase().trim();

        if(userRepository.existsByEmail(normalizedEmail)) {
            throw new EmailAlreadyExistsException(normalizedEmail);
        }

        Developer developer = new Developer();
        developer.setEmail(normalizedEmail);
        developer.setName(registerRequest.getName());

        String passwordHash = passwordEncoder.encode(registerRequest.getPassword());

        User user = new User();
        user.setEmail(normalizedEmail);
        user.setPasswordHash(passwordHash);
        user.setRole(UserRole.DEVELOPER);
        user.setDeveloperProfile(developer);

        User savedUser =  userRepository.save(user);

        return AuthResponseDTO.of(
                user.getId(),
                developer.getName(),
                user.getEmail(),
                user.getRole().toString(),
                "Registration successful. User profile created"
        );


    }

    @Override
    public AuthResponseDTO login(LoginRequestDTO loginRequest) {
        String normalize
    }
}
