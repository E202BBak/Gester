package com.backend.backend.domain.mapping.controller;

import com.backend.backend.domain.mapping.dto.GestureDto;
import com.backend.backend.domain.mapping.service.GestureService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/gestures")
@RequiredArgsConstructor
public class GestureController {

    private final GestureService gestureService;

    @GetMapping
    public ResponseEntity<List<GestureDto.Response>> findAll() {
        return ResponseEntity.ok(gestureService.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<GestureDto.Response> findById(@PathVariable Long id) {
        return ResponseEntity.ok(gestureService.findById(id));
    }

    @GetMapping("/code/{code}")
    public ResponseEntity<GestureDto.Response> findByCode(@PathVariable String code) {
        return ResponseEntity.ok(gestureService.findByCode(code));
    }

    @PostMapping
    public ResponseEntity<GestureDto.Response> create(@RequestBody GestureDto.Request request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(gestureService.create(request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<GestureDto.Response> update(@PathVariable Long id, @RequestBody GestureDto.Request request) {
        return ResponseEntity.ok(gestureService.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        gestureService.delete(id);
        return ResponseEntity.noContent().build();
    }
}