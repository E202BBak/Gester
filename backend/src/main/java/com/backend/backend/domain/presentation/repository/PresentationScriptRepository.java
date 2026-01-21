package com.backend.backend.domain.presentation.repository;

import com.backend.backend.domain.presentation.dao.PresentationScriptDao;
import com.backend.backend.domain.presentation.entity.PresentationScript;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class PresentationScriptRepository {

    private final PresentationScriptDao presentationScriptDao;

    public List<PresentationScript> findAll() {
        return presentationScriptDao.findAll();
    }

    public Optional<PresentationScript> findById(Long id) {
        return presentationScriptDao.findById(id);
    }

    public List<PresentationScript> findByPresentationId(Long presentationId) {
        return presentationScriptDao.findByPresentationId(presentationId);
    }

    public Optional<PresentationScript> findLatestByPresentationId(Long presentationId) {
        return presentationScriptDao.findLatestByPresentationId(presentationId);
    }

    public PresentationScript save(PresentationScript script) {
        if (script.getId() == null) {
            presentationScriptDao.insert(script);
        } else {
            presentationScriptDao.update(script);
        }
        return script;
    }

    public void deleteById(Long id) {
        presentationScriptDao.delete(id);
    }

    public boolean existsById(Long id) {
        return presentationScriptDao.findById(id).isPresent();
    }
}