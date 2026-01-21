package com.backend.backend.domain.mapping.dto;

import com.backend.backend.domain.mapping.entity.Mapping;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

public class MappingDto {

    @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CreateRequest {
        private String name;
        private String note;
        private List<MappingItemDto.Request> items;
    }

    @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class UpdateRequest {
        private String name;
        private String note;
        private List<MappingItemDto.Request> items;
    }

    @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Response {
        private Long id;
        private Long accountId;
        private String name;
        private Boolean isActive;
        private String changeType;
        private String note;
        private LocalDateTime createdAt;
        private LocalDateTime updatedAt;
        private List<MappingItemDto.Response> items;

        public static Response from(Mapping mapping) {
            return Response.builder()
                    .id(mapping.getId())
                    .accountId(mapping.getAccount() != null ? mapping.getAccount().getId() : null)
                    .name(mapping.getName())
                    .isActive(mapping.getIsActive())
                    .changeType(mapping.getChangeType() != null ? mapping.getChangeType().name() : null)
                    .note(mapping.getNote())
                    .createdAt(mapping.getCreatedAt())
                    .updatedAt(mapping.getUpdatedAt())
                    .build();
        }

        public static Response from(Mapping mapping, List<MappingItemDto.Response> items) {
            return Response.builder()
                    .id(mapping.getId())
                    .accountId(mapping.getAccount() != null ? mapping.getAccount().getId() : null)
                    .name(mapping.getName())
                    .isActive(mapping.getIsActive())
                    .changeType(mapping.getChangeType() != null ? mapping.getChangeType().name() : null)
                    .note(mapping.getNote())
                    .createdAt(mapping.getCreatedAt())
                    .updatedAt(mapping.getUpdatedAt())
                    .items(items)
                    .build();
        }
    }

    @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class SimpleResponse {
        private Long id;
        private String name;
        private Boolean isActive;
        private LocalDateTime createdAt;

        public static SimpleResponse from(Mapping mapping) {
            return SimpleResponse.builder()
                    .id(mapping.getId())
                    .name(mapping.getName())
                    .isActive(mapping.getIsActive())
                    .createdAt(mapping.getCreatedAt())
                    .build();
        }
    }
}