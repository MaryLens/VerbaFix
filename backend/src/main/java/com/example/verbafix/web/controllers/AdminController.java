package com.example.verbafix.web.controllers;

import com.example.verbafix.dao.repositories.AudioRecordRepository;
import com.example.verbafix.dao.repositories.UserRepository;
import com.example.verbafix.web.dto.UserProfileResponseDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor
public class AdminController {

    private final UserRepository userRepository;
    private final AudioRecordRepository audioRecordRepository;

    @GetMapping("/users")
    public List<UserProfileResponseDTO> getAllUsers() {
        return userRepository.findAll()
                .stream()
                .map(u -> new UserProfileResponseDTO(u.getId(), u.getUsername(), u.getEmail(), u.getAvatarUrl(), null, u.getRoles()))
                .collect(Collectors.toList());
    }

    @GetMapping("/stats")
    public Map<String, Object> getStats() {
        LocalDate now = LocalDate.now();
        LocalDate monthAgo = now.minusMonths(1);

        Map<String, Object> stats = new HashMap<>();
        stats.put("totalUsers", userRepository.count());
        stats.put("totalAudios", audioRecordRepository.count());
        stats.put("newUsersThisMonth", userRepository.countByCreatedAtAfter(monthAgo.atStartOfDay()));
        stats.put("newAudiosThisMonth", audioRecordRepository.countByCreatedAtAfter(monthAgo.atStartOfDay()));
        stats.put("totalCleaned", audioRecordRepository.countByCleanedFilePathIsNotNull());
        return stats;
    }

}


