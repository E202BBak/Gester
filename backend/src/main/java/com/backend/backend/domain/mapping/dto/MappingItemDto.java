package com.backend.backend.domain.mapping.dto;

import com.backend.backend.domain.mapping.entity.MappingItem;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

public class MappingItemDto {

    @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Request {
        private Long gestureId;
        private Long actionId;
        private Integer sortOrder;
    }

    @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Response {
        private Long id;
        private Long mappingId;
        private Long gestureId;
        private Long actionId;
        private Integer sortOrder;
        private GestureDto.Response gesture;
        private ActionDto.Response action;

        public static Response from(MappingItem item) {
            return Response.builder()
                    .id(item.getId())
                    .mappingId(item.getMapping() != null ? item.getMapping().getId() : null)
                    .gestureId(item.getGestureId())
                    .actionId(item.getActionId())
                    .sortOrder(item.getSortOrder())
                    .build();
        }

        public static Response from(MappingItem item, GestureDto.Response gesture, ActionDto.Response action) {
            return Response.builder()
                    .id(item.getId())
                    .mappingId(item.getMapping() != null ? item.getMapping().getId() : null)
                    .gestureId(item.getGestureId())
                    .actionId(item.getActionId())
                    .sortOrder(item.getSortOrder())
                    .gesture(gesture)
                    .action(action)
                    .build();
        }
    }
}