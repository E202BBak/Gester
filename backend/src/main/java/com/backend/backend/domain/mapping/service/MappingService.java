package com.backend.backend.domain.mapping.service;

import com.backend.backend.domain.auth.entity.Account;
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
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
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
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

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
                .account(mapping.getAccount())
                .name(mapping.getName())
                .isActive(true)
                .changeType(Mapping.ChangeType.APPLY_PRESET)
                .note(mapping.getNote())
                .createdAt(mapping.getCreatedAt())
                .updatedAt(LocalDateTime.now())
                .build();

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
    }
}