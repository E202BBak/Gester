package com.backend.backend.domain.presentation.dto;

import com.backend.backend.domain.presentation.entity.Presentation;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

public class PresentationDto {

    @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CreateRequest {
        private String title;
    }

    @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class UpdateRequest {
        private String title;
        private LocalDateTime startedAt;
        private LocalDateTime endedAt;
    }

    @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Response {
        private Long id;
        private Long accountId;
        private String title;
        private LocalDateTime startedAt;
        private LocalDateTime endedAt;
        private LocalDateTime createdAt;

        public static Response from(Presentation presentation) {
            return Response.builder()
                    .id(presentation.getId())
                    .accountId(presentation.getAccount() != null ? presentation.getAccount().getId() : null)
                    .title(presentation.getTitle())
                    .startedAt(presentation.getStartedAt())
                    .endedAt(presentation.getEndedAt())
                    .createdAt(presentation.getCreatedAt())
                    .build();
        }
    }

    @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class SimpleResponse {
        private Long id;
        private String title;
        private LocalDateTime startedAt;
        private LocalDateTime endedAt;
        private LocalDateTime createdAt;

        public static SimpleResponse from(Presentation presentation) {
            return SimpleResponse.builder()
                    .id(presentation.getId())
                    .title(presentation.getTitle())
                    .startedAt(presentation.getStartedAt())
                    .endedAt(presentation.getEndedAt())
                    .createdAt(presentation.getCreatedAt())
                    .build();
        }
    }
}