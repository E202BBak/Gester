package com.backend.backend.domain.presentation.repository;

import com.backend.backend.domain.presentation.dao.PresentationAudioDao;
import com.backend.backend.domain.presentation.entity.PresentationAudio;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class PresentationAudioRepository {

    private final PresentationAudioDao presentationAudioDao;

    public List<PresentationAudio> findAll() {
        return presentationAudioDao.findAll();
    }

    public Optional<PresentationAudio> findById(Long id) {
        return presentationAudioDao.findById(id);
    }

    public List<PresentationAudio> findByPresentationId(Long presentationId) {
        return presentationAudioDao.findByPresentationId(presentationId);
    }

    public Optional<PresentationAudio> findLatestByPresentationId(Long presentationId) {
        return presentationAudioDao.findLatestByPresentationId(presentationId);
    }

    public PresentationAudio save(PresentationAudio audio) {
        if (audio.getId() == null) {
            presentationAudioDao.insert(audio);
        } else {
            presentationAudioDao.update(audio);
        }
        return audio;
    }

    public void deleteById(Long id) {
        presentationAudioDao.delete(id);
    }

    public boolean existsById(Long id) {
        return presentationAudioDao.findById(id).isPresent();
    }
}