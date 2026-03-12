package com.example.verbafix.web.controllers;

import com.example.verbafix.business.services.AudioAnalysisService;
import com.example.verbafix.business.services.AudioService;
import com.example.verbafix.dao.models.AudioRecord;
import com.example.verbafix.dao.repositories.AudioRecordRepository;
import com.example.verbafix.web.dto.AudioRecordResponseDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/api/audio")
@RequiredArgsConstructor
public class AudioController {

    private final AudioService audioService;
    private final AudioAnalysisService audioAnalysisService;
    private final AudioRecordRepository audioRecordRepository;

    @PostMapping("/upload")
    public ResponseEntity<AudioRecordResponseDTO> upload(
            @RequestParam("file") MultipartFile file,
            Principal principal) throws IOException {
        return ResponseEntity.ok(audioService.uploadAudio(principal.getName(), file));
    }

    @GetMapping("/my")
    public ResponseEntity<List<AudioRecordResponseDTO>> getMyAudios(Principal principal) {
        return ResponseEntity.ok(audioService.getUserAudios(principal.getName()));
    }

    @PostMapping("/{id}/analyze")
    public ResponseEntity<AudioRecordResponseDTO> analyze(
            @PathVariable Long id,
            Principal principal) {
        getOwnedRecord(id, principal.getName());
        return ResponseEntity.ok(audioAnalysisService.analyze(id));
    }

    @GetMapping("/{id}/report")
    public ResponseEntity<AudioRecordResponseDTO> getReport(
            @PathVariable Long id, Principal principal) {
        AudioRecord audioRecord = getOwnedRecord(id, principal.getName());
        return ResponseEntity.ok(audioAnalysisService.toResponse(audioRecord));
    }

    @GetMapping("/{id}/pdf")
    public ResponseEntity<byte[]> downloadPdf(@PathVariable Long id, Principal principal) throws IOException {
        getOwnedRecord(id, principal.getName());
        byte[] pdf = audioAnalysisService.generatePdf(id);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=report_" + id + ".pdf")
                .contentType(MediaType.APPLICATION_PDF)
                .body(pdf);
    }

    @GetMapping("/{id}/clean")
    public ResponseEntity<Resource> cleanAudio(@PathVariable Long id, Principal principal) throws IOException {
        getOwnedRecord(id, principal.getName());
        return audioAnalysisService.cleanAudio(id);
    }

    @GetMapping("/{id}/stream")
    public ResponseEntity<Resource> streamAudio(@PathVariable Long id, Principal principal) throws IOException {
        AudioRecord audioRecord = getOwnedRecord(id, principal.getName());
        Path path = Paths.get(audioRecord.getFilePath());
        Resource resource = new FileSystemResource(path);
        String contentType = audioRecord.getOriginalFilename().endsWith(".mp3")
                ? "audio/mpeg" : "audio/wav";
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(contentType))
                .body(resource);
    }

    @GetMapping("/{id}/stream-cleaned")
    public ResponseEntity<Resource> streamCleaned(@PathVariable Long id, Principal principal) throws IOException {
        AudioRecord audioRecord = getOwnedRecord(id, principal.getName());
        Path path = Paths.get(audioRecord.getCleanedFilePath());
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType("audio/wav"))
                .body(new FileSystemResource(path));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteAudio(@PathVariable Long id, Principal principal) {
        audioService.deleteAudio(id, principal.getName());
        return ResponseEntity.noContent().build();
    }

    private AudioRecord getOwnedRecord(Long id, String username) {
        AudioRecord audioRecord = audioRecordRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        if (!audioRecord.getUser().getUsername().equals(username))
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        return audioRecord;
    }


}

