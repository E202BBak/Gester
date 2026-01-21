package com.backend.backend.domain.mapping.dao;

import com.backend.backend.domain.mapping.entity.Action;
import com.backend.backend.domain.mapping.mapper.ActionMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class ActionDao {

    private final ActionMapper actionMapper;

    public List<Action> findAll() {
        return actionMapper.findAll();
    }

    public Optional<Action> findById(Long id) {
        return Optional.ofNullable(actionMapper.findById(id));
    }

    public Optional<Action> findByCode(String code) {
        return Optional.ofNullable(actionMapper.findByCode(code));
    }

    public int insert(Action action) {
        return actionMapper.insert(action);
    }

    public int update(Action action) {
        return actionMapper.update(action);
    }

    public int delete(Long id) {
        return actionMapper.delete(id);
    }
}