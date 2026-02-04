package com.backend.backend.domain.mapping.service;

<<<<<<< HEAD
import com.backend.backend.domain.mapping.dto.GestureDto;
import com.backend.backend.domain.mapping.entity.Gesture;
import com.backend.backend.domain.mapping.repository.GestureRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class GestureService {

    private final GestureRepository gestureRepository;

    public List<GestureDto.Response> findAll() {
        return gestureRepository.findAll().stream()
                .map(GestureDto.Response::from)
                .collect(Collectors.toList());
    }

    public GestureDto.Response findById(Long id) {
        Gesture gesture = gestureRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Gesture not found with id: " + id));
        return GestureDto.Response.from(gesture);
    }

    public GestureDto.Response findByCode(String code) {
        Gesture gesture = gestureRepository.findByCode(code)
                .orElseThrow(() -> new IllegalArgumentException("Gesture not found with code: " + code));
        return GestureDto.Response.from(gesture);
    }

    @Transactional
    public GestureDto.Response create(GestureDto.Request request) {
        if (gestureRepository.existsByCode(request.getCode())) {
            throw new IllegalArgumentException("Gesture already exists with code: " + request.getCode());
        }
        Gesture gesture = request.toEntity();
        gestureRepository.save(gesture);
        return GestureDto.Response.from(gesture);
    }

    @Transactional
    public GestureDto.Response update(Long id, GestureDto.Request request) {
        Gesture existingGesture = gestureRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Gesture not found with id: " + id));

        Gesture updatedGesture = Gesture.builder()
                .id(id)
                .code(request.getCode())
                .name(request.getName())
                .description(request.getDescription())
                .imageUrl(request.getImageUrl())
                .build();

        gestureRepository.save(updatedGesture);
        return GestureDto.Response.from(updatedGesture);
    }

    @Transactional
    public void delete(Long id) {
        if (!gestureRepository.existsById(id)) {
            throw new IllegalArgumentException("Gesture not found with id: " + id);
        }
        gestureRepository.deleteById(id);
    }
}
=======
import com.backend.backend.domain.mapping.dto.GestureResponse;
import com.backend.backend.domain.mapping.mapper.GestureMapper;
import com.backend.backend.domain.mapping.validator.MappingItemValidator;
import com.backend.backend.global.exception.CustomException;
import com.backend.backend.global.exception.ErrorCode;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class GestureService {
    private final GestureMapper gestureMapper;
    private final MappingItemValidator validator;

    public List<GestureResponse> findNotUseGesture(int mappingId){
        validator.validatePositiveId(mappingId);

        List<GestureResponse> gestureList = gestureMapper.findNotUseMapping(mappingId);

        if (gestureList == null || gestureList.isEmpty()) {
            throw new CustomException(ErrorCode.GESTURE_NOT_FOUND);
        }

        return gestureList;
    }

}
>>>>>>> aee3d798a1a7a72b8741bf93bb62567d0c2e02c3
