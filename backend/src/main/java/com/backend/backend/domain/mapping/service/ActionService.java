package com.backend.backend.domain.mapping.service;

<<<<<<< HEAD
import com.backend.backend.domain.mapping.dto.ActionDto;
import com.backend.backend.domain.mapping.entity.Action;
import com.backend.backend.domain.mapping.repository.ActionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ActionService {

    private final ActionRepository actionRepository;

    public List<ActionDto.Response> findAll() {
        return actionRepository.findAll().stream()
                .map(ActionDto.Response::from)
                .collect(Collectors.toList());
    }

    public ActionDto.Response findById(Long id) {
        Action action = actionRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Action not found with id: " + id));
        return ActionDto.Response.from(action);
    }

    public ActionDto.Response findByCode(String code) {
        Action action = actionRepository.findByCode(code)
                .orElseThrow(() -> new IllegalArgumentException("Action not found with code: " + code));
        return ActionDto.Response.from(action);
    }

    @Transactional
    public ActionDto.Response create(ActionDto.Request request) {
        if (actionRepository.existsByCode(request.getCode())) {
            throw new IllegalArgumentException("Action already exists with code: " + request.getCode());
        }
        Action action = request.toEntity();
        actionRepository.save(action);
        return ActionDto.Response.from(action);
    }

    @Transactional
    public ActionDto.Response update(Long id, ActionDto.Request request) {
        Action existingAction = actionRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Action not found with id: " + id));

        Action updatedAction = Action.builder()
                .id(id)
                .code(request.getCode())
                .name(request.getName())
                .description(request.getDescription())
                .build();

        actionRepository.save(updatedAction);
        return ActionDto.Response.from(updatedAction);
    }

    @Transactional
    public void delete(Long id) {
        if (!actionRepository.existsById(id)) {
            throw new IllegalArgumentException("Action not found with id: " + id);
        }
        actionRepository.deleteById(id);
    }
}
=======
import com.backend.backend.domain.mapping.dto.ActionResponse;
import com.backend.backend.domain.mapping.mapper.ActionMapper;
import com.backend.backend.domain.mapping.validator.MappingItemValidator;
import com.backend.backend.global.exception.CustomException;
import com.backend.backend.global.exception.ErrorCode;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ActionService {
    private final ActionMapper actionMapper;
    private final MappingItemValidator validator;

    public List<ActionResponse> findNotUseAction(int mappingId){
        validator.validatePositiveId(mappingId);

        List<ActionResponse> actionList = actionMapper.findNotUseMapping(mappingId);

        if (actionList == null || actionList.isEmpty()) {
            throw new CustomException(ErrorCode.ACTION_NOT_FOUND);
        }

        return actionList;
    }

    public List<ActionResponse> findAllActionsWithGesture(int mappingId){
        validator.validatePositiveId(mappingId);

        List<ActionResponse> actionList = actionMapper.findAllWithGesture(mappingId);

        if (actionList == null || actionList.isEmpty()) {
            throw new CustomException(ErrorCode.ACTION_NOT_FOUND);
        }

        return actionList;
    }
}
>>>>>>> aee3d798a1a7a72b8741bf93bb62567d0c2e02c3
