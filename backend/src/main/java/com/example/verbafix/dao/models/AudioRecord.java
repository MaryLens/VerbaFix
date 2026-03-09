package com.example.verbafix.dao.models;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "audio_records")
public class AudioRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "user_id")
    private User user;

    private String originalFilename;
    private String filePath;
    private String status;

    @Column(columnDefinition = "text")
    private String transcript;

    @Column(columnDefinition = "text")
    private String reportJson;

    private String cleanedFilePath;

    private LocalDateTime createdAt;

    @PrePersist
    public void prePersist() {
        this.createdAt = LocalDateTime.now();
        this.status = "UPLOADED";
    }
}

