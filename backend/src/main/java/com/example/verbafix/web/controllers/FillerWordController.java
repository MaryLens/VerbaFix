package com.example.verbafix.web.controllers;

import com.example.verbafix.dao.models.FillerWord;
import com.example.verbafix.dao.repositories.FillerWordRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/filler-words")
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor
public class FillerWordController {

    private final FillerWordRepository fillerWordRepository;

    @GetMapping
    public List<FillerWord> getAll() {
        return fillerWordRepository.findAll();
    }

    @PostMapping
    public FillerWord add(@RequestBody FillerWord word) {
        word.setActive(true);
        return fillerWordRepository.save(word);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        fillerWordRepository.deleteById(id);
    }

    @PutMapping("/{id}/toggle")
    public FillerWord toggle(@PathVariable Long id) {
        FillerWord fw = fillerWordRepository.findById(id).orElseThrow();
        fw.setActive(!fw.isActive());
        return fillerWordRepository.save(fw);
    }
}

