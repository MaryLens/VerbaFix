package com.example.verbafix.web.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.Set;

@Data
@AllArgsConstructor
public class UserProfileResponseDTO {
    private Long id;
    private String username;
    private String email;
    private String avatarUrl;
    private String token;
    private Set<String> roles;
}
