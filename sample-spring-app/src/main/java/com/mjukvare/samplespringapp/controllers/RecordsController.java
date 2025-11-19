package com.mjukvare.samplespringapp.controllers;

import com.mjukvare.samplespringapp.repositories.DemoRecord;
import com.mjukvare.samplespringapp.repositories.RecordsRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/records")
public class RecordsController {

    public RecordsController(RecordsRepository repository) {
        this.repository = repository;
    }

    private final RecordsRepository repository;

    @GetMapping
    public ResponseEntity<List<DemoRecord>> get() {
        List<DemoRecord> records = repository.findAll();
        return ResponseEntity.ok(records);
    }
}
