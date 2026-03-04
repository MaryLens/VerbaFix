package com.example.verbafix.web.controllers;

import com.example.verbafix.dao.models.FillerWord;
import com.example.verbafix.dao.repositories.FillerWordRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/filler-words/active")
@RequiredArgsConstructor
public class FillerWordForPytonController {
    private final FillerWordRepository fillerWordRepository;
    @GetMapping("/api/filler-words/active")
    public List<FillerWord> getActive() {
        return fillerWordRepository.findByActiveTrue();
    }

}
