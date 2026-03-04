package com.example.verbafix.web.controllers;

import com.example.verbafix.dao.repositories.UserRepository;
import com.example.verbafix.web.dto.UserProfileResponseDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/admin/users")
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor
public class AdminController {

    private final UserRepository userRepository;
    @GetMapping("/api/admin/users")
    @PreAuthorize("hasRole('ADMIN')")
    public List<UserProfileResponseDTO> getAllUsers() {
        return userRepository.findAll()
                .stream()
                .map(u -> new UserProfileResponseDTO(u.getId(), u.getUsername(), u.getEmail(), u.getAvatarUrl(), null))
                .collect(Collectors.toList());
    }

}
