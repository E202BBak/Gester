package com.backend.backend.domain.mapping.service;

import com.backend.backend.domain.auth.entity.Account;
<<<<<<< HEAD
import com.backend.backend.domain.mapping.dto.ActionDto;
import com.backend.backend.domain.mapping.dto.GestureDto;
import com.backend.backend.domain.mapping.dto.MappingDto;
import com.backend.backend.domain.mapping.dto.MappingItemDto;
import com.backend.backend.domain.mapping.entity.Action;
import com.backend.backend.domain.mapping.entity.Gesture;
import com.backend.backend.domain.mapping.entity.Mapping;
import com.backend.backend.domain.mapping.entity.MappingItem;
import com.backend.backend.domain.mapping.repository.ActionRepository;
import com.backend.backend.domain.mapping.repository.GestureRepository;
import com.backend.backend.domain.mapping.repository.MappingItemRepository;
import com.backend.backend.domain.mapping.repository.MappingRepository;
=======
import com.backend.backend.domain.mapping.dto.AddMappingItemRequest;
import com.backend.backend.domain.mapping.dto.MappingCreateRequest;
import com.backend.backend.domain.mapping.dto.MappingDetailItemResponse;
import com.backend.backend.domain.mapping.dto.MappingDetailResponse;
import com.backend.backend.domain.mapping.dto.MappingListResponse;
import com.backend.backend.domain.mapping.entity.Mapping;
import com.backend.backend.domain.mapping.entity.MappingItem;
import com.backend.backend.domain.mapping.mapper.ActionMapper;
import com.backend.backend.domain.mapping.mapper.GestureMapper;
import com.backend.backend.domain.mapping.mapper.MappingItemMapper;
import com.backend.backend.domain.mapping.mapper.MappingMapper;
import com.backend.backend.domain.mapping.validator.MappingItemValidator;
import com.backend.backend.global.exception.CustomException;
import com.backend.backend.global.exception.ErrorCode;
>>>>>>> aee3d798a1a7a72b8741bf93bb62567d0c2e02c3
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
<<<<<<< HEAD
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class MappingService {

    private final MappingRepository mappingRepository;
    private final MappingItemRepository mappingItemRepository;
    private final GestureRepository gestureRepository;
    private final ActionRepository actionRepository;

    public List<MappingDto.SimpleResponse> findAllByAccountId(Long accountId) {
        return mappingRepository.findByAccountId(accountId).stream()
                .map(MappingDto.SimpleResponse::from)
                .collect(Collectors.toList());
    }

    public MappingDto.Response findById(Long id) {
        Mapping mapping = mappingRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Mapping not found with id: " + id));

        List<MappingItemDto.Response> items = getMappingItemsWithDetails(id);
        return MappingDto.Response.from(mapping, items);
    }

    public MappingDto.Response findActiveByAccountId(Long accountId) {
        Mapping mapping = mappingRepository.findActiveByAccountId(accountId)
                .orElseThrow(() -> new IllegalArgumentException("No active mapping found for account: " + accountId));

        List<MappingItemDto.Response> items = getMappingItemsWithDetails(mapping.getId());
        return MappingDto.Response.from(mapping, items);
    }

    @Transactional
    public MappingDto.Response create(Long accountId, MappingDto.CreateRequest request) {
        Account account = Account.builder().id(accountId).build();

        Mapping mapping = Mapping.builder()
                .account(account)
                .name(request.getName())
                .isActive(false)
                .changeType(Mapping.ChangeType.CREATE)
                .note(request.getNote())
=======

@Service
@RequiredArgsConstructor
public class MappingService {
    private final MappingMapper mappingMapper;
    private final MappingItemMapper mappingItemMapper;
    private final GestureMapper gestureMapper;
    private final ActionMapper actionMapper;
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
>>>>>>> aee3d798a1a7a72b8741bf93bb62567d0c2e02c3
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

<<<<<<< HEAD
        mappingRepository.save(mapping);

        if (request.getItems() != null && !request.getItems().isEmpty()) {
            saveMappingItems(mapping, request.getItems());
        }

        List<MappingItemDto.Response> items = getMappingItemsWithDetails(mapping.getId());
        return MappingDto.Response.from(mapping, items);
    }

    @Transactional
    public MappingDto.Response update(Long id, MappingDto.UpdateRequest request) {
        Mapping existingMapping = mappingRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Mapping not found with id: " + id));

        Mapping updatedMapping = Mapping.builder()
                .id(id)
                .account(existingMapping.getAccount())
                .name(request.getName())
                .isActive(existingMapping.getIsActive())
                .changeType(Mapping.ChangeType.UPDATE)
                .note(request.getNote())
                .createdAt(existingMapping.getCreatedAt())
                .updatedAt(LocalDateTime.now())
                .build();

        mappingRepository.save(updatedMapping);

        if (request.getItems() != null) {
            mappingItemRepository.deleteByMappingId(id);
            saveMappingItems(updatedMapping, request.getItems());
        }

        List<MappingItemDto.Response> items = getMappingItemsWithDetails(id);
        return MappingDto.Response.from(updatedMapping, items);
    }

    @Transactional
    public MappingDto.Response activate(Long id) {
        Mapping mapping = mappingRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Mapping not found with id: " + id));

        Long accountId = mapping.getAccount().getId();
        mappingRepository.findActiveByAccountId(accountId)
                .ifPresent(activeMapping -> {
                    Mapping deactivated = Mapping.builder()
                            .id(activeMapping.getId())
                            .account(activeMapping.getAccount())
                            .name(activeMapping.getName())
                            .isActive(false)
                            .changeType(activeMapping.getChangeType())
                            .note(activeMapping.getNote())
                            .createdAt(activeMapping.getCreatedAt())
                            .updatedAt(LocalDateTime.now())
                            .build();
                    mappingRepository.save(deactivated);
                });

        Mapping activatedMapping = Mapping.builder()
                .id(id)
=======
        mappingMapper.insert(mapping);

        return mapping;
    }

    @Transactional
    public MappingItem addMappingItem(Long mappingId, AddMappingItemRequest request) {
        // 매핑셋 존재 여부 확인
        Mapping mapping = mappingMapper.findById(mappingId);
        if (mapping == null) {
            throw new CustomException(ErrorCode.SET_NOT_FOUND);
        }

        // 필수 입력값 확인
        if (request.getActionId() == null || request.getGestureId() == null) {
            throw new CustomException(ErrorCode.MISSING_INPUT_VALUE);
        }

        // gesture/action 유효성 확인
        if (!gestureMapper.existsById(request.getGestureId())) {
            throw new CustomException(ErrorCode.MAPPING_INVALID);
        }
        if (!actionMapper.existsById(request.getActionId())) {
            throw new CustomException(ErrorCode.MAPPING_INVALID);
        }

        // 중복 체크 - 같은 gesture가 이미 매핑에 존재하는지
        if (mappingItemMapper.existsByMappingIdAndGestureId(mappingId, request.getGestureId())) {
            throw new CustomException(ErrorCode.DUPLICATE_GESTURE);
        }

        // 중복 체크 - 같은 action이 이미 매핑에 존재하는지
        if (mappingItemMapper.existsByMappingIdAndActionId(mappingId, request.getActionId())) {
            throw new CustomException(ErrorCode.DUPLICATE_ACTION);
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
>>>>>>> aee3d798a1a7a72b8741bf93bb62567d0c2e02c3
                .account(mapping.getAccount())
                .name(mapping.getName())
                .isActive(true)
                .changeType(Mapping.ChangeType.APPLY_PRESET)
                .note(mapping.getNote())
                .createdAt(mapping.getCreatedAt())
                .updatedAt(LocalDateTime.now())
                .build();

<<<<<<< HEAD
        mappingRepository.save(activatedMapping);

        List<MappingItemDto.Response> items = getMappingItemsWithDetails(id);
        return MappingDto.Response.from(activatedMapping, items);
    }

    @Transactional
    public void delete(Long id) {
        if (!mappingRepository.existsById(id)) {
            throw new IllegalArgumentException("Mapping not found with id: " + id);
        }
        mappingItemRepository.deleteByMappingId(id);
        mappingRepository.deleteById(id);
    }

    private void saveMappingItems(Mapping mapping, List<MappingItemDto.Request> items) {
        for (int i = 0; i < items.size(); i++) {
            MappingItemDto.Request itemRequest = items.get(i);
            MappingItem item = MappingItem.builder()
                    .mapping(mapping)
                    .gestureId(itemRequest.getGestureId())
                    .actionId(itemRequest.getActionId())
                    .sortOrder(itemRequest.getSortOrder() != null ? itemRequest.getSortOrder() : i)
                    .build();
            mappingItemRepository.save(item);
        }
    }

    private List<MappingItemDto.Response> getMappingItemsWithDetails(Long mappingId) {
        List<MappingItem> items = mappingItemRepository.findByMappingId(mappingId);
        return items.stream()
                .map(item -> {
                    GestureDto.Response gesture = gestureRepository.findById(item.getGestureId())
                            .map(GestureDto.Response::from)
                            .orElse(null);
                    ActionDto.Response action = actionRepository.findById(item.getActionId())
                            .map(ActionDto.Response::from)
                            .orElse(null);
                    return MappingItemDto.Response.from(item, gesture, action);
                })
                .collect(Collectors.toList());
=======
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
>>>>>>> aee3d798a1a7a72b8741bf93bb62567d0c2e02c3
    }
}