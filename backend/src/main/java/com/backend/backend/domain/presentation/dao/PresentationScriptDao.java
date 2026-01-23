package com.backend.backend.domain.presentation.dao;

import com.backend.backend.domain.presentation.entity.PresentationScript;
import com.backend.backend.domain.presentation.mapper.PresentationScriptMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class PresentationScriptDao {

    private final PresentationScriptMapper presentationScriptMapper;

    public List<PresentationScript> findAll() {
        return presentationScriptMapper.findAll();
    }

    public Optional<PresentationScript> findById(Long id) {
        return Optional.ofNullable(presentationScriptMapper.findById(id));
    }

    public List<PresentationScript> findByPresentationId(Long presentationId) {
        return presentationScriptMapper.findByPresentationId(presentationId);
    }

    public Optional<PresentationScript> findLatestByPresentationId(Long presentationId) {
        return Optional.ofNullable(presentationScriptMapper.findLatestByPresentationId(presentationId));
    }

    public int insert(PresentationScript presentationScript) {
        return presentationScriptMapper.insert(presentationScript);
    }

    public int update(PresentationScript presentationScript) {
        return presentationScriptMapper.update(presentationScript);
    }

    public int delete(Long id) {
        return presentationScriptMapper.delete(id);
    }
}