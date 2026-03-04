package com.example.verbafix.dao.models;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "filler_words")
@Data
public class FillerWord {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;

    private String word;
    private String language; //"ru"/"en"
    private boolean active;

}

