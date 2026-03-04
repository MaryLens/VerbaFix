package com.example.verbafix.dao.repositories;

import com.example.verbafix.dao.models.FillerWord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface FillerWordRepository extends JpaRepository<FillerWord, Long> {
    List<FillerWord> findByActiveTrue();
    List<FillerWord> findByLanguageAndActiveTrue(String language);
}

