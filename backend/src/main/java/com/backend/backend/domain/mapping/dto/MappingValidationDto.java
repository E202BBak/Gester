package com.backend.backend.domain.mapping.dto;

import com.backend.backend.domain.mapping.entity.MappingValidation;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

public class MappingValidationDto {

    @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Response {
        private Long id;
        private Long mappingId;
        private String status;
        private Long issueCodes;
        private String issueMessages;
        private LocalDateTime validatedAt;

        public static Response from(MappingValidation validation) {
            return Response.builder()
                    .id(validation.getId())
                    .mappingId(validation.getMapping() != null ? validation.getMapping().getId() : null)
                    .status(validation.getStatus() != null ? validation.getStatus().name() : null)
                    .issueCodes(validation.getIssueCodes())
                    .issueMessages(validation.getIssueMessages())
                    .validatedAt(validation.getValidatedAt())
                    .build();
        }
    }
}