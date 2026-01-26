package com.backend.backend.domain.mapping.service;

import com.backend.backend.domain.auth.entity.Account;
import com.backend.backend.domain.mapping.dto.AddMappingItemRequest;
import com.backend.backend.domain.mapping.dto.ApplyMappingSetResponse;
import com.backend.backend.domain.mapping.dto.ApplyMappingResponse;
import com.backend.backend.domain.mapping.dto.MappingCreateRequest;
import com.backend.backend.domain.mapping.dto.MappingDetailItemResponse;
import com.backend.backend.domain.mapping.dto.MappingDetailResponse;
import com.backend.backend.domain.mapping.dto.MappingListResponse;
import com.backend.backend.domain.mapping.entity.Mapping;
import com.backend.backend.domain.mapping.entity.MappingItem;
import com.backend.backend.domain.mapping.mapper.MappingItemMapper;
import com.backend.backend.domain.mapping.mapper.MappingMapper;
import com.backend.backend.domain.mapping.validator.MappingItemValidator;
import com.backend.backend.global.exception.CustomException;
import com.backend.backend.global.exception.ErrorCode;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class MappingService {
    private final MappingMapper mappingMapper;
    private final MappingItemMapper mappingItemMapper;
    private final MappingItemValidator validator;

    public List<MappingListResponse> userMappingList(int accountId){
        validator.validatePositiveId(accountId);

        List<MappingListResponse> mappingList = mappingMapper.findUserMappingList(accountId);

        if (mappingList == null || mappingList.isEmpty()) {
            throw new CustomException(ErrorCode.MAPPING_NOT_FOUND);
        }

        return mappingList;
    }

    @Transactional
    public Mapping createMapping(Long accountId, MappingCreateRequest request) {
        if (request.getTitle() == null || request.getTitle().isBlank()) {
            throw new CustomException(ErrorCode.MISSING_INPUT_VALUE);
        }

        Account account = Account.builder().id(accountId).build();//이거 빌더로 설정하지말고 ID는 MYBATIS SQL로 설정하기
        Mapping mapping = Mapping.builder()
                .account(account)
                .name(request.getTitle())
                .isActive(false)
                .changeType(Mapping.ChangeType.CREATE)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        mappingMapper.insert(mapping);

        return mapping;
    }

    @Transactional
    public MappingItem addMappingItem(Long mappingId, AddMappingItemRequest request) {
        Mapping mapping = mappingMapper.findById(mappingId);
        if (mapping == null) {
            throw new CustomException(ErrorCode.MAPPING_NOT_FOUND);
        }

        if (request.getActionId() == null || request.getGestureId() == null) {
            throw new CustomException(ErrorCode.MISSING_INPUT_VALUE);
        }

        MappingItem item = MappingItem.builder()
                .mapping(mapping)
                .gestureId(request.getGestureId())
                .actionId(request.getActionId())
                .build();

        mappingItemMapper.insert(item);

        return item;
    }

    @Transactional
    public Mapping activateMapping(Long mappingId) {
        Mapping mapping = mappingMapper.findById(mappingId);
        if (mapping == null) {
            throw new CustomException(ErrorCode.MAPPING_NOT_FOUND);
        }

        Long accountId = mapping.getAccount().getId();
        mappingMapper.deactivateAllByAccountId(accountId);

        Mapping activatedMapping = Mapping.builder()
                .id(mappingId)
                .account(mapping.getAccount())
                .name(mapping.getName())
                .isActive(true)
                .changeType(Mapping.ChangeType.APPLY_PRESET)
                .note(mapping.getNote())
                .createdAt(mapping.getCreatedAt())
                .updatedAt(LocalDateTime.now())
                .build();

        mappingMapper.update(activatedMapping);
        return activatedMapping;
    }

    @Transactional
    public void deleteMapping(Long mappingId) {
        Mapping mapping = mappingMapper.findById(mappingId);
        if (mapping == null) {
            throw new CustomException(ErrorCode.MAPPING_NOT_FOUND);
        }

        mappingItemMapper.deleteByMappingId(mappingId);
        mappingMapper.delete(mappingId);
    }

    @Transactional(readOnly = true)
    public MappingDetailResponse getMappingDetail(Long mappingId) {
        Mapping mapping = mappingMapper.findById(mappingId);
        if (mapping == null) {
            throw new CustomException(ErrorCode.MAPPING_NOT_FOUND);
        }

        List<MappingDetailItemResponse> items = mappingItemMapper.findDetailByMappingId(mappingId);

        return MappingDetailResponse.builder()
                .presetId(mapping.getId())
                .title(mapping.getName())
                .items(items)
                .build();
    }

    @Transactional
    public ApplyMappingSetResponse applyMappingSet(Long presetId) {
        Mapping mapping = mappingMapper.findById(presetId);
        if (mapping == null) {
            throw new CustomException(ErrorCode.MAPPING_PRESET_NOT_FOUND);
        }

        if (mapping.getIsActive()) {
            throw new CustomException(ErrorCode.MAPPING_PRESET_ALREADY_ACTIVE);
        }

        Long accountId = mapping.getAccount().getId();
        Mapping previousMapping = mappingMapper.findActiveByAccountId(accountId);

        ApplyMappingResponse previousPreset = null;
        if (previousMapping != null) {
            previousPreset = ApplyMappingResponse.builder()
                    .mappingId(previousMapping.getId())
                    .title(previousMapping.getName())
                    .build();
        }

        mappingMapper.deactivateAllByAccountId(accountId);

        Mapping activatedMapping = Mapping.builder()
                .id(presetId)
                .account(mapping.getAccount())
                .name(mapping.getName())
                .isActive(true)
                .changeType(Mapping.ChangeType.APPLY_PRESET)
                .note(mapping.getNote())
                .createdAt(mapping.getCreatedAt())
                .updatedAt(LocalDateTime.now())
                .build();

        mappingMapper.update(activatedMapping);

        ApplyMappingResponse appliedPreset = ApplyMappingResponse.builder()
                .mappingId(activatedMapping.getId())
                .title(activatedMapping.getName())
                .build();

        return ApplyMappingSetResponse.builder()
                .appliedPreset(appliedPreset)
                .previousPreset(previousPreset)
                .appliedAt(OffsetDateTime.now())
                .build();
    }
}