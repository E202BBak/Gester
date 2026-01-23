package com.backend.backend.domain.mapping.controller;

import com.backend.backend.domain.mapping.dto.ActionDto;
import com.backend.backend.domain.mapping.service.ActionService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/actions")
@RequiredArgsConstructor
public class ActionController {

    private final ActionService actionService;

    @GetMapping
    public ResponseEntity<List<ActionDto.Response>> findAll() {
        return ResponseEntity.ok(actionService.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<ActionDto.Response> findById(@PathVariable Long id) {
        return ResponseEntity.ok(actionService.findById(id));
    }

    @GetMapping("/code/{code}")
    public ResponseEntity<ActionDto.Response> findByCode(@PathVariable String code) {
        return ResponseEntity.ok(actionService.findByCode(code));
    }

    @PostMapping
    public ResponseEntity<ActionDto.Response> create(@RequestBody ActionDto.Request request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(actionService.create(request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ActionDto.Response> update(@PathVariable Long id, @RequestBody ActionDto.Request request) {
        return ResponseEntity.ok(actionService.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        actionService.delete(id);
        return ResponseEntity.noContent().build();
    }
}