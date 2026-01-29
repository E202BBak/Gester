package com.backend.backend.domain.presentation.service;

import com.backend.backend.domain.presentation.dto.FeedbackDto;
import com.backend.backend.domain.presentation.entity.Feedback;
import com.backend.backend.domain.presentation.entity.Presentation;
import com.backend.backend.domain.presentation.repository.FeedbackRepository;
import com.backend.backend.domain.presentation.repository.PresentationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class FeedbackService {

    private final FeedbackRepository feedbackRepository;
    private final PresentationRepository presentationRepository;

    public FeedbackDto.Response findById(Long id) {
        Feedback feedback = feedbackRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Feedback not found with id: " + id));
        return FeedbackDto.Response.from(feedback);
    }

    public FeedbackDto.Response findByPresentationId(Long presentationId) {
        Feedback feedback = feedbackRepository.findByPresentationId(presentationId)
                .orElseThrow(() -> new IllegalArgumentException("Feedback not found for presentation: " + presentationId));
        return FeedbackDto.Response.from(feedback);
    }

    @Transactional
    public FeedbackDto.Response create(FeedbackDto.CreateRequest request) {
        Presentation presentation = presentationRepository.findById(request.getPresentationId())
                .orElseThrow(() -> new IllegalArgumentException("Presentation not found with id: " + request.getPresentationId()));

        Feedback feedback = Feedback.builder()
                .presentation(presentation)
                .alignmentStatus(Feedback.AlignmentStatus.PENDING)
                .createdAt(LocalDateTime.now())
                .build();

        feedbackRepository.save(feedback);
        return FeedbackDto.Response.from(feedback);
    }

    @Transactional
    public FeedbackDto.Response update(Long id, FeedbackDto.UpdateRequest request) {
        Feedback existingFeedback = feedbackRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Feedback not found with id: " + id));

        Feedback.AlignmentStatus status = request.getAlignmentStatus() != null
                ? Feedback.AlignmentStatus.valueOf(request.getAlignmentStatus())
                : existingFeedback.getAlignmentStatus();

        Feedback updatedFeedback = Feedback.builder()
                .id(id)
                .presentation(existingFeedback.getPresentation())
                .alignmentStatus(status)
                .alignmentMatchScore(request.getAlignmentMatchScore() != null ? request.getAlignmentMatchScore() : existingFeedback.getAlignmentMatchScore())
                .alignmentErrorMessage(request.getAlignmentErrorMessage() != null ? request.getAlignmentErrorMessage() : existingFeedback.getAlignmentErrorMessage())
                .summary(request.getSummary() != null ? request.getSummary() : existingFeedback.getSummary())
                .alignmentOmission(request.getAlignmentOmission() != null ? request.getAlignmentOmission() : existingFeedback.getAlignmentOmission())
                .alignmentSpeed(request.getAlignmentSpeed() != null ? request.getAlignmentSpeed() : existingFeedback.getAlignmentSpeed())
                .alignmentPronun(request.getAlignmentPronun() != null ? request.getAlignmentPronun() : existingFeedback.getAlignmentPronun())
                .createdAt(existingFeedback.getCreatedAt())
                .finishedAt(status == Feedback.AlignmentStatus.DONE ? LocalDateTime.now() : existingFeedback.getFinishedAt())
                .build();

        feedbackRepository.save(updatedFeedback);
        return FeedbackDto.Response.from(updatedFeedback);
    }

    @Transactional
    public void delete(Long id) {
        if (!feedbackRepository.existsById(id)) {
            throw new IllegalArgumentException("Feedback not found with id: " + id);
        }
        feedbackRepository.deleteById(id);
    }
}