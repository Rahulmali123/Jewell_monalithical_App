package com.jewell.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.jewell.dto.KarigarServiceDto;
import com.jewell.service.KarigarServiceService;

@RestController
@RequestMapping("/api/karigar-services")
public class KarigarServiceController {

    @Autowired
    private KarigarServiceService service;

    @PostMapping
    public ResponseEntity<KarigarServiceDto> create(@RequestBody KarigarServiceDto dto) {
       
    	KarigarServiceDto saved = service.createService(dto);
    	return ResponseEntity.ok(saved);
    }

    @GetMapping("/{id}")
    public ResponseEntity<KarigarServiceDto> getById(@PathVariable Long id) 
    {
    	KarigarServiceDto dto = service.getServiceById(id);
        return ResponseEntity.ok(dto);
    }

    @GetMapping
    public ResponseEntity<Page<KarigarServiceDto>> getAll(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(service.getAllServices(page, size));
    }

    @PutMapping("/{id}")
    public ResponseEntity<KarigarServiceDto> update(@PathVariable Long id,
                                                    @RequestBody KarigarServiceDto dto) {
        return ResponseEntity.ok(service.updateService(id, dto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> delete(@PathVariable Long id) {
        service.deleteService(id);
        return ResponseEntity.ok("Service deleted successfully");
    }
}
