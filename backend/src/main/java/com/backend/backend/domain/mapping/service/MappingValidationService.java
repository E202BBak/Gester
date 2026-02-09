package com.backend.backend.domain.mapping.service;

import com.backend.backend.domain.mapping.dto.MappingValidationDto;
import com.backend.backend.domain.mapping.entity.Mapping;
import com.backend.backend.domain.mapping.entity.MappingItem;
import com.backend.backend.domain.mapping.entity.MappingValidation;
import com.backend.backend.domain.mapping.repository.ActionRepository;
import com.backend.backend.domain.mapping.repository.GestureRepository;
import com.backend.backend.domain.mapping.repository.MappingItemRepository;
import com.backend.backend.domain.mapping.repository.MappingRepository;
import com.backend.backend.domain.mapping.repository.MappingValidationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class MappingValidationService {

    private final MappingValidationRepository mappingValidationRepository;
    private final MappingRepository mappingRepository;
    private final MappingItemRepository mappingItemRepository;
    private final GestureRepository gestureRepository;
    private final ActionRepository actionRepository;

    public MappingValidationDto.Response findByMappingId(Long mappingId) {
        MappingValidation validation = mappingValidationRepository.findByMappingId(mappingId)
                .orElseThrow(() -> new IllegalArgumentException("Validation not found for mapping: " + mappingId));
        return MappingValidationDto.Response.from(validation);
    }

    @Transactional
    public MappingValidationDto.Response validate(Long mappingId) {
        Mapping mapping = mappingRepository.findById(mappingId)
                .orElseThrow(() -> new IllegalArgumentException("Mapping not found with id: " + mappingId));

        List<MappingItem> items = mappingItemRepository.findByMappingId(mappingId);
        List<String> issues = new ArrayList<>();
        long issueCodes = 0;

        if (items.isEmpty()) {
            issues.add("Mapping has no items");
            issueCodes |= 1;
        }

        Set<Long> usedGestures = new HashSet<>();
        for (MappingItem item : items) {
            if (!gestureRepository.existsById(item.getGestureId())) {
                issues.add("Invalid gesture ID: " + item.getGestureId());
                issueCodes |= 2;
            }

            if (!actionRepository.existsById(item.getActionId())) {
                issues.add("Invalid action ID: " + item.getActionId());
                issueCodes |= 4;
            }

            if (usedGestures.contains(item.getGestureId())) {
                issues.add("Duplicate gesture ID: " + item.getGestureId());
                issueCodes |= 8;
            }
            usedGestures.add(item.getGestureId());
        }

        MappingValidation.ValidationStatus status = issues.isEmpty()
                ? MappingValidation.ValidationStatus.PASSED
                : MappingValidation.ValidationStatus.FAILED;

        MappingValidation validation = MappingValidation.builder()
                .mapping(mapping)
                .status(status)
                .issueCodes(issueCodes)
                .issueMessages(String.join("; ", issues))
                .validatedAt(LocalDateTime.now())
                .build();

        mappingValidationRepository.findByMappingId(mappingId)
                .ifPresent(existing -> validation.builder().id(existing.getId()).build());

        mappingValidationRepository.save(validation);
        return MappingValidationDto.Response.from(validation);
    }
}