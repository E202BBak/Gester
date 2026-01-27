package com.backend.backend.domain.mapping.controller;

<<<<<<< HEAD
import com.backend.backend.domain.mapping.dto.MappingDto;
import com.backend.backend.domain.mapping.dto.MappingValidationDto;
import com.backend.backend.domain.mapping.service.MappingService;
import com.backend.backend.domain.mapping.service.MappingValidationService;
=======
import com.backend.backend.domain.mapping.dto.AddMappingItemRequest;
import com.backend.backend.domain.mapping.dto.AddMappingItemResponse;
import com.backend.backend.domain.mapping.dto.ApiResponse;
import com.backend.backend.domain.mapping.dto.MappingCreateRequest;
import com.backend.backend.domain.mapping.dto.MappingCreateResponse;
import com.backend.backend.domain.mapping.dto.MappingDetailResponse;
import com.backend.backend.domain.mapping.entity.Mapping;
import com.backend.backend.domain.mapping.entity.MappingItem;
import com.backend.backend.domain.mapping.service.MappingService;
>>>>>>> aee3d798a1a7a72b8741bf93bb62567d0c2e02c3
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

<<<<<<< HEAD
import java.util.List;

@RestController
@RequestMapping("/api/mappings")
=======
@RestController
@RequestMapping("/v1/mappings")
>>>>>>> aee3d798a1a7a72b8741bf93bb62567d0c2e02c3
@RequiredArgsConstructor
public class MappingController {

    private final MappingService mappingService;
<<<<<<< HEAD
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
=======

    @PostMapping("/create")
    public ResponseEntity<MappingCreateResponse> createMapping(
            @RequestHeader("X-Account-Id") Long accountId,//이거 헤더말고 request로 받아오기
            @RequestBody MappingCreateRequest request) {

        Mapping mapping = mappingService.createMapping(accountId, request);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(MappingCreateResponse.success(mapping.getId()));
    }

    @PostMapping("/{mappingId}/add-item")
    public ResponseEntity<AddMappingItemResponse> addMapping(
            @PathVariable Long mappingId,
            @RequestBody AddMappingItemRequest request) {

        MappingItem item = mappingService.addMappingItem(mappingId, request);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(AddMappingItemResponse.success(item.getId()));
    }

    @GetMapping("/{mappingId}")
    public ResponseEntity<ApiResponse<MappingDetailResponse>> getMappingDetail(
            @PathVariable Long mappingId) {

        MappingDetailResponse detail = mappingService.getMappingDetail(mappingId);

        return ResponseEntity.ok(ApiResponse.<MappingDetailResponse>builder()
                .isSuccess(true)
                .code("COMMON200")
                .message("매핑셋 상세 조회 성공")
                .data(detail)
                .build());
>>>>>>> aee3d798a1a7a72b8741bf93bb62567d0c2e02c3
    }
}