package com.backend.backend.domain.mapping.dto;

import com.backend.backend.domain.mapping.entity.Gesture;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

public class GestureDto {

    @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Request {
        private String code;
        private String name;
        private String description;
        private String imageUrl;

        public Gesture toEntity() {
            return Gesture.builder()
                    .code(code)
                    .name(name)
                    .description(description)
                    .imageUrl(imageUrl)
                    .build();
        }
    }

    @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Response {
        private Long id;
        private String code;
        private String name;
        private String description;
        private String imageUrl;

        public static Response from(Gesture gesture) {
            return Response.builder()
                    .id(gesture.getId())
                    .code(gesture.getCode())
                    .name(gesture.getName())
                    .description(gesture.getDescription())
                    .imageUrl(gesture.getImageUrl())
                    .build();
        }
    }
}