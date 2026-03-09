package com.example.verbafix.web.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
public class AudioRecordResponseDTO {
    private Long id;
    private String originalFilename;
    private String status;
    private String transcript;
    private String reportJson;
    private LocalDateTime createdAt;
    private boolean cleaned;

}
