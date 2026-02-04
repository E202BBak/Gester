package com.backend.backend.domain.presentation.dao;

import com.backend.backend.domain.presentation.entity.Feedback;
import com.backend.backend.domain.presentation.mapper.FeedbackMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class FeedbackDao {

    private final FeedbackMapper feedbackMapper;

    public List<Feedback> findAll() {
        return feedbackMapper.findAll();
    }

    public Optional<Feedback> findById(Long id) {
        return Optional.ofNullable(feedbackMapper.findById(id));
    }

    public Optional<Feedback> findByPresentationId(Long presentationId) {
        return Optional.ofNullable(feedbackMapper.findByPresentationId(presentationId));
    }

    public int insert(Feedback feedback) {
        return feedbackMapper.insert(feedback);
    }

    public int update(Feedback feedback) {
        return feedbackMapper.update(feedback);
    }

    public int delete(Long id) {
        return feedbackMapper.delete(id);
    }
}