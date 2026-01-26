package com.backend.backend.domain.mapping.controller;

import com.backend.backend.domain.mapping.dto.MappingDto;
import com.backend.backend.domain.mapping.dto.MappingValidationDto;
import com.backend.backend.domain.mapping.service.MappingService;
import com.backend.backend.domain.mapping.service.MappingValidationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/mappings")
@RequiredArgsConstructor
public class MappingController {

    private final MappingService mappingService;
    private final MappingValidationService mappingValidationService;

    @GetMapping("/account/{accountId}")
    public ResponseEntity<List<MappingDto.SimpleResponse>> findAllByAccountId(@PathVariable Long accountId) {
        return ResponseEntity.ok(mappingService.findAllByAccountId(accountId));
    }

    @GetMapping("/{id}")
    public ResponseEntity<MappingDto.Response> findById(@PathVariable Long id) {
        return ResponseEntity.ok(mappingService.findById(id));
    }

    @GetMapping("/account/{accountId}/active")
    public ResponseEntity<MappingDto.Response> findActiveByAccountId(@PathVariable Long accountId) {
        return ResponseEntity.ok(mappingService.findActiveByAccountId(accountId));
    }

    @PostMapping("/account/{accountId}")
    public ResponseEntity<MappingDto.Response> create(
            @PathVariable Long accountId,
            @RequestBody MappingDto.CreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(mappingService.create(accountId, request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<MappingDto.Response> update(
            @PathVariable Long id,
            @RequestBody MappingDto.UpdateRequest request) {
        return ResponseEntity.ok(mappingService.update(id, request));
    }

    @PostMapping("/{id}/activate")
    public ResponseEntity<MappingDto.Response> activate(@PathVariable Long id) {
        return ResponseEntity.ok(mappingService.activate(id));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        mappingService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/validate")
    public ResponseEntity<MappingValidationDto.Response> validate(@PathVariable Long id) {
        return ResponseEntity.ok(mappingValidationService.validate(id));
    }

    @GetMapping("/{id}/validation")
    public ResponseEntity<MappingValidationDto.Response> getValidation(@PathVariable Long id) {
        return ResponseEntity.ok(mappingValidationService.findByMappingId(id));
    }
}