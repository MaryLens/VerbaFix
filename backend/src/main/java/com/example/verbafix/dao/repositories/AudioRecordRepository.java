package com.example.verbafix.dao.repositories;

import com.example.verbafix.dao.models.AudioRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface AudioRecordRepository extends JpaRepository<AudioRecord, Long> {
    List<AudioRecord> findByUserUsernameOrderByCreatedAtDesc(String username);
    long countByCleanedFilePathIsNotNull();
    long countByCreatedAtAfter(LocalDateTime date);
}

