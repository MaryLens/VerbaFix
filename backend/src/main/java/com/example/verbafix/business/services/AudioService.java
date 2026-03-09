package com.example.verbafix.business.services;

import com.example.verbafix.dao.models.AudioRecord;
import com.example.verbafix.dao.models.User;
import com.example.verbafix.dao.repositories.AudioRecordRepository;
import com.example.verbafix.dao.repositories.UserRepository;
import com.example.verbafix.web.dto.AudioRecordResponseDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AudioService {
    private final AudioRecordRepository audioRecordRepository;
    private final UserRepository userRepository;

    public AudioRecordResponseDTO uploadAudio(String username, MultipartFile file) throws IOException {
        String uploadDir = System.getProperty("user.dir") + "/uploads/audio/";
        Files.createDirectories(Paths.get(uploadDir));

        String filename = username + "_" + System.currentTimeMillis() + "_" + file.getOriginalFilename();
        Path path = Paths.get(uploadDir + filename);
        Files.write(path, file.getBytes());

        User user = userRepository.findByUsername(username);

        AudioRecord record = new AudioRecord();
        record.setUser(user);
        record.setOriginalFilename(file.getOriginalFilename());
        record.setFilePath(path.toString());

        audioRecordRepository.save(record);

        return toResponse(record);
    }

    public List<AudioRecordResponseDTO> getUserAudios(String username) {
        return audioRecordRepository
                .findByUserUsernameOrderByCreatedAtDesc(username)
                .stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    public AudioRecordResponseDTO toResponse(AudioRecord r) {
        return new AudioRecordResponseDTO(
                r.getId(), r.getOriginalFilename(),
                r.getStatus(), r.getTranscript(),
                r.getReportJson(), r.getCreatedAt(),
                r.getCleanedFilePath() != null
        );
    }

    public void deleteAudio(Long id, String username) {
        AudioRecord record = audioRecordRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Not found"));
        if (!record.getUser().getUsername().equals(username)) {
            throw new RuntimeException("Access denied");
        }
        try { Files.deleteIfExists(Paths.get(record.getFilePath())); } catch (IOException ignored) {}
        if (record.getCleanedFilePath() != null) {
            try { Files.deleteIfExists(Paths.get(record.getCleanedFilePath())); } catch (IOException ignored) {}
        }

        audioRecordRepository.deleteById(id);
    }

}

