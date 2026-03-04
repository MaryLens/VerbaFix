package com.example.verbafix.web.controllers;

import com.example.verbafix.business.services.UserService;
import com.example.verbafix.web.dto.UpdateProfileRequestDTO;
import com.example.verbafix.web.dto.UserProfileResponseDTO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.security.Principal;

@RestController
@RequestMapping("/api/user")
@RequiredArgsConstructor
@Tag(name = "User", description = "Profile management")
public class UserController {

    private final UserService userService;

    @GetMapping("/profile")
    @Operation(summary = "Get current user profile")
    public ResponseEntity<UserProfileResponseDTO> getProfile(Principal principal) {
        return ResponseEntity.ok(userService.getProfile(principal.getName()));
    }

    @PutMapping("/profile")
    @Operation(summary = "Update username or password")
    public ResponseEntity<UserProfileResponseDTO> updateProfile(
            Principal principal,
            @RequestBody UpdateProfileRequestDTO request) {
        return ResponseEntity.ok(userService.updateProfile(principal.getName(), request));
    }

    @PostMapping("/avatar")
    @Operation(summary = "Upload avatar image")
    public ResponseEntity<UserProfileResponseDTO> uploadAvatar(
            Principal principal,
            @RequestParam("file") MultipartFile file) throws IOException {
        return ResponseEntity.ok(userService.uploadAvatar(principal.getName(), file));
    }
}
