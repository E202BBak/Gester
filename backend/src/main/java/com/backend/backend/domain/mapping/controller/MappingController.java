package com.backend.backend.domain.mapping.controller;

import com.backend.backend.domain.mapping.dto.AddMappingItemRequest;
import com.backend.backend.domain.mapping.dto.AddMappingItemResponse;
import com.backend.backend.domain.mapping.dto.ApiResponse;
import com.backend.backend.domain.mapping.dto.ApplyMappingSetResponse;
import com.backend.backend.domain.mapping.dto.MappingCreateRequest;
import com.backend.backend.domain.mapping.dto.MappingCreateResponse;
import com.backend.backend.domain.mapping.dto.MappingDetailResponse;
import com.backend.backend.domain.mapping.entity.Mapping;
import com.backend.backend.domain.mapping.entity.MappingItem;
import com.backend.backend.domain.mapping.service.MappingService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/v1/mappings")
@RequiredArgsConstructor
public class MappingController {

    private final MappingService mappingService;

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
    }

    @PostMapping("/{presetId}/apply")
    public ResponseEntity<ApiResponse<ApplyMappingSetResponse>> applyMappingSet(
            @PathVariable Long presetId) {

        ApplyMappingSetResponse response = mappingService.applyMappingSet(presetId);

        return ResponseEntity.ok(ApiResponse.<ApplyMappingSetResponse>builder()
                .isSuccess(true)
                .code("COMMON200")
                .message("대표 매핑셋 적용 성공")
                .data(response)
                .build());
    }
}