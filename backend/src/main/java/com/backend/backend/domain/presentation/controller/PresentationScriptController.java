package com.backend.backend.domain.presentation.controller;

import com.backend.backend.domain.presentation.dto.PresentationScriptDto;
import com.backend.backend.domain.presentation.service.PresentationScriptService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/presentation-scripts")
@RequiredArgsConstructor
public class PresentationScriptController {

    private final PresentationScriptService presentationScriptService;

    @GetMapping("/{id}")
    public ResponseEntity<PresentationScriptDto.Response> findById(@PathVariable Long id) {
        return ResponseEntity.ok(presentationScriptService.findById(id));
    }

    @GetMapping("/presentation/{presentationId}")
    public ResponseEntity<List<PresentationScriptDto.Response>> findByPresentationId(@PathVariable Long presentationId) {
        return ResponseEntity.ok(presentationScriptService.findByPresentationId(presentationId));
    }

    @GetMapping("/presentation/{presentationId}/latest")
    public ResponseEntity<PresentationScriptDto.Response> findLatestByPresentationId(@PathVariable Long presentationId) {
        return ResponseEntity.ok(presentationScriptService.findLatestByPresentationId(presentationId));
    }

    @PostMapping
    public ResponseEntity<PresentationScriptDto.Response> create(@RequestBody PresentationScriptDto.CreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(presentationScriptService.create(request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<PresentationScriptDto.Response> update(
            @PathVariable Long id,
            @RequestBody PresentationScriptDto.UpdateRequest request) {
        return ResponseEntity.ok(presentationScriptService.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        presentationScriptService.delete(id);
        return ResponseEntity.noContent().build();
    }
}