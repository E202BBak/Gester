package com.backend.backend.domain.mapping.dto;

import com.backend.backend.domain.mapping.entity.Action;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

public class ActionDto {

    @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Request {
        private String code;
        private String name;
        private String description;

        public Action toEntity() {
            return Action.builder()
                    .code(code)
                    .name(name)
                    .description(description)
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

        public static Response from(Action action) {
            return Response.builder()
                    .id(action.getId())
                    .code(action.getCode())
                    .name(action.getName())
                    .description(action.getDescription())
                    .build();
        }
    }
}