package com.backend.backend.domain.presentation.controller;

import com.backend.backend.domain.presentation.dto.PresentationDto;
import com.backend.backend.domain.presentation.service.PresentationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/presentations")
@RequiredArgsConstructor
public class PresentationController {

    private final PresentationService presentationService;

    @GetMapping("/account/{accountId}")
    public ResponseEntity<List<PresentationDto.SimpleResponse>> findAllByAccountId(@PathVariable Long accountId) {
        return ResponseEntity.ok(presentationService.findAllByAccountId(accountId));
    }

    @GetMapping("/{id}")
    public ResponseEntity<PresentationDto.Response> findById(@PathVariable Long id) {
        return ResponseEntity.ok(presentationService.findById(id));
    }

    @PostMapping("/account/{accountId}")
    public ResponseEntity<PresentationDto.Response> create(
            @PathVariable Long accountId,
            @RequestBody PresentationDto.CreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(presentationService.create(accountId, request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<PresentationDto.Response> update(
            @PathVariable Long id,
            @RequestBody PresentationDto.UpdateRequest request) {
        return ResponseEntity.ok(presentationService.update(id, request));
    }

    @PostMapping("/{id}/start")
    public ResponseEntity<PresentationDto.Response> start(@PathVariable Long id) {
        return ResponseEntity.ok(presentationService.start(id));
    }

    @PostMapping("/{id}/end")
    public ResponseEntity<PresentationDto.Response> end(@PathVariable Long id) {
        return ResponseEntity.ok(presentationService.end(id));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        presentationService.delete(id);
        return ResponseEntity.noContent().build();
    }
}