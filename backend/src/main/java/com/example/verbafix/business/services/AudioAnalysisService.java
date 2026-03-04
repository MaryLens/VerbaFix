package com.example.verbafix.business.services;

import com.example.verbafix.dao.models.AudioRecord;
import com.example.verbafix.dao.repositories.AudioRecordRepository;
import com.example.verbafix.web.dto.AudioRecordResponseDTO;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class AudioAnalysisService {

    private final AudioRecordRepository audioRecordRepository;

    private final RestTemplate restTemplate = new RestTemplate();
    private static final String PYTHON_URL = "http://localhost:8000/analyze";

    public AudioRecordResponseDTO analyze(Long audioId) {
        AudioRecord record = audioRecordRepository.findById(audioId)
                .orElseThrow(() -> new RuntimeException("Audio not found"));

        record.setStatus("ANALYZING");
        audioRecordRepository.save(record);

        try {
            Map<String, String> request = new HashMap<>();
            request.put("file_path", record.getFilePath());

            ResponseEntity<Map> response = restTemplate.postForEntity(
                    PYTHON_URL, request, Map.class
            );

            Map result = response.getBody();

            ObjectMapper mapper = new ObjectMapper();
            record.setTranscript((String) result.get("transcript"));
            record.setReportJson(mapper.writeValueAsString(result));
            record.setStatus("DONE");

        } catch (Exception e) {
            record.setStatus("ERROR");
        }

        audioRecordRepository.save(record);
        return toResponse(record);
    }

    public AudioRecordResponseDTO toResponse(AudioRecord r) {
        return new AudioRecordResponseDTO(
                r.getId(), r.getOriginalFilename(),
                r.getStatus(), r.getTranscript(),
                r.getReportJson(), r.getCreatedAt()
        );
    }
}
