package com.backend.backend.domain.mapping.repository;

import com.backend.backend.domain.mapping.dao.GestureDao;
import com.backend.backend.domain.mapping.entity.Gesture;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class GestureRepository {

    private final GestureDao gestureDao;

    public List<Gesture> findAll() {
        return gestureDao.findAll();
    }

    public Optional<Gesture> findById(Long id) {
        return gestureDao.findById(id);
    }

    public Optional<Gesture> findByCode(String code) {
        return gestureDao.findByCode(code);
    }

    public Gesture save(Gesture gesture) {
        if (gesture.getId() == null) {
            gestureDao.insert(gesture);
        } else {
            gestureDao.update(gesture);
        }
        return gesture;
    }

    public void deleteById(Long id) {
        gestureDao.delete(id);
    }

    public boolean existsById(Long id) {
        return gestureDao.findById(id).isPresent();
    }

    public boolean existsByCode(String code) {
        return gestureDao.findByCode(code).isPresent();
    }
}