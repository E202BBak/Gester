package com.backend.backend.domain.presentation.controller;

import com.backend.backend.domain.presentation.dto.FeedbackDto;
import com.backend.backend.domain.presentation.service.FeedbackService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/feedbacks")
@RequiredArgsConstructor
public class FeedbackController {

    private final FeedbackService feedbackService;

    @GetMapping("/{id}")
    public ResponseEntity<FeedbackDto.Response> findById(@PathVariable Long id) {
        return ResponseEntity.ok(feedbackService.findById(id));
    }

    @GetMapping("/presentation/{presentationId}")
    public ResponseEntity<FeedbackDto.Response> findByPresentationId(@PathVariable Long presentationId) {
        return ResponseEntity.ok(feedbackService.findByPresentationId(presentationId));
    }

    @PostMapping
    public ResponseEntity<FeedbackDto.Response> create(@RequestBody FeedbackDto.CreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(feedbackService.create(request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<FeedbackDto.Response> update(
            @PathVariable Long id,
            @RequestBody FeedbackDto.UpdateRequest request) {
        return ResponseEntity.ok(feedbackService.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        feedbackService.delete(id);
        return ResponseEntity.noContent().build();
    }
}