package com.backend.backend.domain.presentation.dto;

import com.backend.backend.domain.presentation.entity.PresentationScript;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

public class PresentationScriptDto {

    @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CreateRequest {
        private Long presentationId;
        private String scriptText;
    }

    @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class UpdateRequest {
        private String scriptText;
    }

    @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Response {
        private Long id;
        private Long presentationId;
        private String scriptText;
        private Integer version;
        private LocalDateTime createdAt;

        public static Response from(PresentationScript script) {
            return Response.builder()
                    .id(script.getId())
                    .presentationId(script.getPresentation() != null ? script.getPresentation().getId() : null)
                    .scriptText(script.getScriptText())
                    .version(script.getVersion())
                    .createdAt(script.getCreatedAt())
                    .build();
        }
    }
}