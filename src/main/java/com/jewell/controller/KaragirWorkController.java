package com.jewell.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.jewell.dto.KaragirWorkDto;
import com.jewell.service.KaragirWorkService;

@RestController
@RequestMapping("/api/karagir-work")
public class KaragirWorkController {

    @Autowired
    private KaragirWorkService karagirWorkService;

    // Create new work
//    @PostMapping
//    public ResponseEntity<KaragirWorkDto> createWork(@RequestBody KaragirWorkDto dto) {
//        KaragirWorkDto saved = karagirWorkService.saveWork(dto);
//        return ResponseEntity.ok(saved);
//    }

    // Update existing work
    @PutMapping("/{id}")
    public ResponseEntity<KaragirWorkDto> updateWork(@PathVariable Long id, @RequestBody KaragirWorkDto dto)
   {
        KaragirWorkDto updated = karagirWorkService.updateWork(id, dto);
        return ResponseEntity.ok(updated);
    }

    // Get all work entries
    @GetMapping
    public ResponseEntity<List<KaragirWorkDto>> getAllWork() {
        List<KaragirWorkDto> list = karagirWorkService.getAllWork();
        return ResponseEntity.ok(list);
    }

    // Get a single work by ID
    @GetMapping("/{id}")
    public ResponseEntity<KaragirWorkDto> getWorkById(@PathVariable Long id) {
        KaragirWorkDto dto = karagirWorkService.getWorkById(id);
        return ResponseEntity.ok(dto);
    }

    // Delete work by ID
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteWork(@PathVariable Long id) {
        karagirWorkService.deleteWork(id);
        return ResponseEntity.ok("Work deleted successfully");
    }
}