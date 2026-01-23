package com.backend.backend.domain.mapping.repository;

import com.backend.backend.domain.mapping.dao.ActionDao;
import com.backend.backend.domain.mapping.entity.Action;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class ActionRepository {

    private final ActionDao actionDao;

    public List<Action> findAll() {
        return actionDao.findAll();
    }

    public Optional<Action> findById(Long id) {
        return actionDao.findById(id);
    }

    public Optional<Action> findByCode(String code) {
        return actionDao.findByCode(code);
    }

    public Action save(Action action) {
        if (action.getId() == null) {
            actionDao.insert(action);
        } else {
            actionDao.update(action);
        }
        return action;
    }

    public void deleteById(Long id) {
        actionDao.delete(id);
    }

    public boolean existsById(Long id) {
        return actionDao.findById(id).isPresent();
    }

    public boolean existsByCode(String code) {
        return actionDao.findByCode(code).isPresent();
    }
}