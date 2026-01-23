package com.backend.backend.domain.mapping.dao;

import com.backend.backend.domain.mapping.entity.Gesture;
import com.backend.backend.domain.mapping.mapper.GestureMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class GestureDao {

    private final GestureMapper gestureMapper;

    public List<Gesture> findAll() {
        return gestureMapper.findAll();
    }

    public Optional<Gesture> findById(Long id) {
        return Optional.ofNullable(gestureMapper.findById(id));
    }

    public Optional<Gesture> findByCode(String code) {
        return Optional.ofNullable(gestureMapper.findByCode(code));
    }

    public int insert(Gesture gesture) {
        return gestureMapper.insert(gesture);
    }

    public int update(Gesture gesture) {
        return gestureMapper.update(gesture);
    }

    public int delete(Long id) {
        return gestureMapper.delete(id);
    }
}