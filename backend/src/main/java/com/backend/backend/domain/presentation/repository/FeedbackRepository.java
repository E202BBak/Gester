package com.backend.backend.domain.presentation.repository;

import com.backend.backend.domain.presentation.dao.FeedbackDao;
import com.backend.backend.domain.presentation.entity.Feedback;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class FeedbackRepository {

    private final FeedbackDao feedbackDao;

    public List<Feedback> findAll() {
        return feedbackDao.findAll();
    }

    public Optional<Feedback> findById(Long id) {
        return feedbackDao.findById(id);
    }

    public Optional<Feedback> findByPresentationId(Long presentationId) {
        return feedbackDao.findByPresentationId(presentationId);
    }

    public Feedback save(Feedback feedback) {
        if (feedback.getId() == null) {
            feedbackDao.insert(feedback);
        } else {
            feedbackDao.update(feedback);
        }
        return feedback;
    }

    public void deleteById(Long id) {
        feedbackDao.delete(id);
    }

    public boolean existsById(Long id) {
        return feedbackDao.findById(id).isPresent();
    }
}