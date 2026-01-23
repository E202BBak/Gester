package com.backend.backend.domain.presentation.dto;

import com.backend.backend.domain.presentation.entity.Feedback;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class FeedbackDto {

    @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CreateRequest {
        private Long presentationId;
    }

    @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class UpdateRequest {
        private String alignmentStatus;
        private BigDecimal alignmentMatchScore;
        private String alignmentErrorMessage;
        private String summary;
        private String alignmentOmission;
        private String alignmentSpeed;
        private String alignmentPronun;
    }

    @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Response {
        private Long id;
        private Long presentationId;
        private String alignmentStatus;
        private BigDecimal alignmentMatchScore;
        private String alignmentErrorMessage;
        private String summary;
        private String alignmentOmission;
        private String alignmentSpeed;
        private String alignmentPronun;
        private LocalDateTime createdAt;
        private LocalDateTime finishedAt;

        public static Response from(Feedback feedback) {
            return Response.builder()
                    .id(feedback.getId())
                    .presentationId(feedback.getPresentation() != null ? feedback.getPresentation().getId() : null)
                    .alignmentStatus(feedback.getAlignmentStatus() != null ? feedback.getAlignmentStatus().name() : null)
                    .alignmentMatchScore(feedback.getAlignmentMatchScore())
                    .alignmentErrorMessage(feedback.getAlignmentErrorMessage())
                    .summary(feedback.getSummary())
                    .alignmentOmission(feedback.getAlignmentOmission())
                    .alignmentSpeed(feedback.getAlignmentSpeed())
                    .alignmentPronun(feedback.getAlignmentPronun())
                    .createdAt(feedback.getCreatedAt())
                    .finishedAt(feedback.getFinishedAt())
                    .build();
        }
    }
}