package com.example.verbafix.web.dto;

import lombok.Data;

@Data
public class UpdateProfileRequestDTO {
    private String username;
    private String currentPassword;
    private String newPassword;
}
