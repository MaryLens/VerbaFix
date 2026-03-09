package com.example.verbafix.business.services;

import com.example.verbafix.dao.models.AudioRecord;
import com.example.verbafix.dao.repositories.AudioRecordRepository;
import com.example.verbafix.web.dto.AudioRecordResponseDTO;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.itextpdf.io.font.PdfEncodings;
import com.itextpdf.kernel.font.PdfFont;
import com.itextpdf.kernel.font.PdfFontFactory;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.element.Paragraph;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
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
                r.getReportJson(), r.getCreatedAt(),
                r.getCleanedFilePath() != null
        );
    }

    public byte[] generatePdf(Long audioId) throws IOException {
        AudioRecord record = audioRecordRepository.findById(audioId)
                .orElseThrow(() -> new RuntimeException("Not found"));

        ObjectMapper mapper = new ObjectMapper();
        Map report = record.getReportJson() != null
                ? mapper.readValue(record.getReportJson(), Map.class)
                : new HashMap();

        String language = (String) report.getOrDefault("language", "en");
        boolean isRu = "ru".equals(language);

        PdfFont font = PdfFontFactory.createFont(
                "C:/Windows/Fonts/arial.ttf", PdfEncodings.IDENTITY_H);
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        Document doc = new Document(new PdfDocument(new PdfWriter(out)));
        doc.setFont(font);

        doc.add(new Paragraph("VerbaFix — " + (isRu ? "Отчёт об анализе речи" : "Analysis Report"))
                .setFontSize(20).simulateBold());
        doc.add(new Paragraph((isRu ? "Файл: " : "File: ") + record.getOriginalFilename()).setFontSize(12));
        doc.add(new Paragraph((isRu ? "Дата: " : "Date: ") + record.getCreatedAt().toString()).setFontSize(10));
        doc.add(new Paragraph(" "));

        doc.add(new Paragraph(isRu ? "Транскрипция" : "Transcript").setFontSize(14).simulateBold());
        doc.add(new Paragraph(record.getTranscript() != null ? record.getTranscript() : "—").setFontSize(11));
        doc.add(new Paragraph(" "));

        Map fillers = (Map) report.getOrDefault("fillers", new HashMap<>());
        Map found = (Map) fillers.getOrDefault("found", new HashMap<>());
        doc.add(new Paragraph((isRu ? "Слова-паразиты: " : "Filler Words: ") + fillers.getOrDefault("total", 0))
                .setFontSize(14).simulateBold());
        if (found.isEmpty()) {
            doc.add(new Paragraph("  " + (isRu ? "Не обнаружено" : "None detected")).setFontSize(11));
        } else {
            found.forEach((word, count) ->
                    doc.add(new Paragraph("  • \"" + word + "\" — " + count + "x").setFontSize(11)));
        }
        doc.add(new Paragraph(" "));

        Map pauses = (Map) report.getOrDefault("pauses", new HashMap<>());
        doc.add(new Paragraph(isRu ? "Паузы" : "Pauses").setFontSize(14).simulateBold());
        doc.add(new Paragraph("  " + (isRu ? "Длинных пауз: " : "Long pauses: ") + pauses.getOrDefault("long_pauses_count", 0)).setFontSize(11));
        doc.add(new Paragraph("  " + (isRu ? "Время речи: " : "Speech duration: ") + pauses.getOrDefault("speech_duration", 0) + "s").setFontSize(11));
        doc.add(new Paragraph("  " + (isRu ? "Общая длина: " : "Total duration: ") + pauses.getOrDefault("total_duration", 0) + "s").setFontSize(11));
        doc.add(new Paragraph(" "));

        Map repetitions = (Map) report.getOrDefault("repetitions", new HashMap<>());
        doc.add(new Paragraph(isRu ? "Повторы слов" : "Word Repetitions").setFontSize(14).simulateBold());
        doc.add(new Paragraph("  " + (isRu ? "Количество: " : "Count: ") + repetitions.getOrDefault("count", 0)).setFontSize(11));
        doc.add(new Paragraph(" "));

        List recs = (List) report.getOrDefault("recommendations", new ArrayList<>());
        doc.add(new Paragraph(isRu ? "Рекомендации" : "Recommendations").setFontSize(14).simulateBold());
        recs.forEach(r -> doc.add(new Paragraph("  • " + r).setFontSize(11)));

        doc.close();
        return out.toByteArray();
    }


    public ResponseEntity<Resource> cleanAudio(Long audioId) throws IOException {
        AudioRecord record = audioRecordRepository.findById(audioId)
                .orElseThrow(() -> new RuntimeException("Not found"));

        if (record.getCleanedFilePath() != null) {
            Path path = Paths.get(record.getCleanedFilePath());
            Resource resource = new FileSystemResource(path);
            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION,
                            "attachment; filename=cleaned_" + record.getOriginalFilename())
                    .contentType(MediaType.parseMediaType("audio/wav"))
                    .body(resource);
        }

        Map<String, String> request = new HashMap<>();
        request.put("file_path", record.getFilePath());

        ResponseEntity<Map> response = restTemplate.postForEntity(
                "http://localhost:8000/clean", request, Map.class
        );

        String cleanedPath = (String) response.getBody().get("cleaned_path");

        record.setCleanedFilePath(cleanedPath);
        audioRecordRepository.save(record);

        Path path = Paths.get(cleanedPath);
        Resource resource = new FileSystemResource(path);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=cleaned_" + record.getOriginalFilename())
                .contentType(MediaType.parseMediaType("audio/wav"))
                .body(resource);
    }


}
