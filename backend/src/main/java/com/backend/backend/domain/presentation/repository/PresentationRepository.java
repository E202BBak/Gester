package com.backend.backend.domain.presentation.repository;

import com.backend.backend.domain.presentation.dao.PresentationDao;
import com.backend.backend.domain.presentation.entity.Presentation;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class PresentationRepository {

    private final PresentationDao presentationDao;

    public List<Presentation> findAll() {
        return presentationDao.findAll();
    }

    public Optional<Presentation> findById(Long id) {
        return presentationDao.findById(id);
    }

    public List<Presentation> findByAccountId(Long accountId) {
        return presentationDao.findByAccountId(accountId);
    }

    public Presentation save(Presentation presentation) {
        if (presentation.getId() == null) {
            presentationDao.insert(presentation);
        } else {
            presentationDao.update(presentation);
        }
        return presentation;
    }

    public void deleteById(Long id) {
        presentationDao.delete(id);
    }

    public boolean existsById(Long id) {
        return presentationDao.findById(id).isPresent();
    }
}