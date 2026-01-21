package com.backend.backend.domain.presentation.controller;

import com.backend.backend.domain.presentation.dto.PresentationAudioDto;
import com.backend.backend.domain.presentation.service.PresentationAudioService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/presentation-audios")
@RequiredArgsConstructor
public class PresentationAudioController {

    private final PresentationAudioService presentationAudioService;

    @GetMapping("/{id}")
    public ResponseEntity<PresentationAudioDto.Response> findById(@PathVariable Long id) {
        return ResponseEntity.ok(presentationAudioService.findById(id));
    }

    @GetMapping("/presentation/{presentationId}")
    public ResponseEntity<List<PresentationAudioDto.Response>> findByPresentationId(@PathVariable Long presentationId) {
        return ResponseEntity.ok(presentationAudioService.findByPresentationId(presentationId));
    }

    @GetMapping("/presentation/{presentationId}/latest")
    public ResponseEntity<PresentationAudioDto.Response> findLatestByPresentationId(@PathVariable Long presentationId) {
        return ResponseEntity.ok(presentationAudioService.findLatestByPresentationId(presentationId));
    }

    @PostMapping
    public ResponseEntity<PresentationAudioDto.Response> create(@RequestBody PresentationAudioDto.CreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(presentationAudioService.create(request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<PresentationAudioDto.Response> update(
            @PathVariable Long id,
            @RequestBody PresentationAudioDto.UpdateRequest request) {
        return ResponseEntity.ok(presentationAudioService.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        presentationAudioService.delete(id);
        return ResponseEntity.noContent().build();
    }
}