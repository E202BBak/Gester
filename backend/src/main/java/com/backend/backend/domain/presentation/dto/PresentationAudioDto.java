package com.backend.backend.domain.presentation.dto;

import com.backend.backend.domain.presentation.entity.PresentationAudio;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

public class PresentationAudioDto {

    @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CreateRequest {
        private Long presentationId;
        private String s3Key;
        private Integer durationMs;
        private Integer sampleRate;
    }

    @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class UpdateRequest {
        private String s3Key;
        private Integer durationMs;
        private Integer sampleRate;
    }

    @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Response {
        private Long id;
        private Long presentationId;
        private String s3Key;
        private Integer durationMs;
        private Integer sampleRate;
        private LocalDateTime createdAt;

        public static Response from(PresentationAudio audio) {
            return Response.builder()
                    .id(audio.getId())
                    .presentationId(audio.getPresentation() != null ? audio.getPresentation().getId() : null)
                    .s3Key(audio.getS3Key())
                    .durationMs(audio.getDurationMs())
                    .sampleRate(audio.getSampleRate())
                    .createdAt(audio.getCreatedAt())
                    .build();
        }
    }
}