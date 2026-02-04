package com.backend.backend.domain.presentation.dao;

import com.backend.backend.domain.presentation.entity.Presentation;
import com.backend.backend.domain.presentation.mapper.PresentationMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class PresentationDao {

    private final PresentationMapper presentationMapper;

    public List<Presentation> findAll() {
        return presentationMapper.findAll();
    }

    public Optional<Presentation> findById(Long id) {
        return Optional.ofNullable(presentationMapper.findById(id));
    }

    public List<Presentation> findByAccountId(Long accountId) {
        return presentationMapper.findByAccountId(accountId);
    }

    public int insert(Presentation presentation) {
        return presentationMapper.insert(presentation);
    }

    public int update(Presentation presentation) {
        return presentationMapper.update(presentation);
    }

    public int delete(Long id) {
        return presentationMapper.delete(id);
    }
}