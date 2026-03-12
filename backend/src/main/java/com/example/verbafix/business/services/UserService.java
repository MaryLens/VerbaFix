package com.example.verbafix.business.services;

import com.example.verbafix.business.security.JwtUtils;
import com.example.verbafix.dao.models.User;
import com.example.verbafix.dao.repositories.UserRepository;
import com.example.verbafix.web.dto.*;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtils jwtUtils;
    private final AuthenticationManager authenticationManager;

    public AuthResponseDTO register(UserRegisterDTO request) {
        if (userRepository.findByUsername(request.getUsername()) != null) {
            throw new RuntimeException("Username already taken");
        }
        User user = new User();
        user.setUsername(request.getUsername());
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setRoles(Set.of("ROLE_USER"));
        userRepository.save(user);
        String token = jwtUtils.generateToken(user.getUsername());
        String role = user.getRoles().contains("ROLE_ADMIN") ? "ADMIN" : "USER";
        return new AuthResponseDTO(token, user.getUsername(), role);
    }

    public AuthResponseDTO login(UserLoginDTO request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword())
        );
        String token = jwtUtils.generateToken(request.getUsername());
        User user = userRepository.findByUsername(request.getUsername());
        String role = user.getRoles().contains("ROLE_ADMIN") ? "ADMIN" : "USER";
        return new AuthResponseDTO(token, request.getUsername(), role);
    }

    public UserProfileResponseDTO getProfile(String username) {
        User user = userRepository.findByUsername(username);
        return new UserProfileResponseDTO(
                user.getId(),
                user.getUsername(),
                user.getEmail(),
                user.getAvatarUrl(),
                null,
                user.getRoles()
        );
    }

    public UserProfileResponseDTO updateProfile(String username, UpdateProfileRequestDTO request) {
        User user = userRepository.findByUsername(username);

        if (request.getUsername() != null && !request.getUsername().isBlank()) {
            user.setUsername(request.getUsername());
        }
        if (request.getNewPassword() != null && !request.getNewPassword().isBlank()) {
            if (!passwordEncoder.matches(request.getCurrentPassword(), user.getPassword())) {
                throw new RuntimeException("Current password is incorrect");
            }
            user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        }
        userRepository.save(user);

        String newToken = jwtUtils.generateToken(user.getUsername());

        return new UserProfileResponseDTO(
                user.getId(), user.getUsername(),
                user.getEmail(), user.getAvatarUrl(), newToken, user.getRoles()
        );
    }

    public UserProfileResponseDTO uploadAvatar(String username, MultipartFile file) throws IOException {
        User user = userRepository.findByUsername(username);

        String uploadDir = System.getProperty("user.dir") + "/uploads/avatars/";
        Files.createDirectories(Paths.get(uploadDir));
        System.out.println("Saving to: " + Paths.get(uploadDir).toAbsolutePath());

        String filename = username + "_" + System.currentTimeMillis() + "_" + file.getOriginalFilename();
        Path path = Paths.get(uploadDir + filename);
        Files.write(path, file.getBytes());

        user.setAvatarUrl("/uploads/avatars/" + filename);
        userRepository.save(user);

        return new UserProfileResponseDTO(user.getId(), user.getUsername(), user.getEmail(), user.getAvatarUrl(), null, user.getRoles());
    }

}
