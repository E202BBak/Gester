package com.backend.backend.domain.presentation.dao;

import com.backend.backend.domain.presentation.entity.PresentationAudio;
import com.backend.backend.domain.presentation.mapper.PresentationAudioMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class PresentationAudioDao {

    private final PresentationAudioMapper presentationAudioMapper;

    public List<PresentationAudio> findAll() {
        return presentationAudioMapper.findAll();
    }

    public Optional<PresentationAudio> findById(Long id) {
        return Optional.ofNullable(presentationAudioMapper.findById(id));
    }

    public List<PresentationAudio> findByPresentationId(Long presentationId) {
        return presentationAudioMapper.findByPresentationId(presentationId);
    }

    public Optional<PresentationAudio> findLatestByPresentationId(Long presentationId) {
        return Optional.ofNullable(presentationAudioMapper.findLatestByPresentationId(presentationId));
    }

    public int insert(PresentationAudio presentationAudio) {
        return presentationAudioMapper.insert(presentationAudio);
    }

    public int update(PresentationAudio presentationAudio) {
        return presentationAudioMapper.update(presentationAudio);
    }

    public int delete(Long id) {
        return presentationAudioMapper.delete(id);
    }
}