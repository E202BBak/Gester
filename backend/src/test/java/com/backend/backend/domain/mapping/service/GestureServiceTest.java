package com.backend.backend.domain.mapping.service;

import com.backend.backend.domain.mapping.dto.GestureResponse;
import com.backend.backend.domain.mapping.mapper.GestureMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("GestureService 테스트")
class GestureServiceTest {

    @Mock
    private GestureMapper gestureMapper;

    @InjectMocks
    private GestureService gestureService;

    private List<GestureResponse> mockGestureList;

    @BeforeEach
    void setUp() {
        mockGestureList = Arrays.asList(
                GestureResponse.builder()
                        .gestureId(1L)
                        .name("손 펴기")
                        .description("손을 활짝 펴는 제스처")
                        .build(),
                GestureResponse.builder()
                        .gestureId(2L)
                        .name("주먹 쥐기")
                        .description("손을 주먹으로 쥐는 제스처")
                        .build(),
                GestureResponse.builder()
                        .gestureId(3L)
                        .name("엄지 올리기")
                        .description("엄지손가락을 올리는 제스처")
                        .build()
        );
    }

    @Test
    @DisplayName("프리셋에서 사용하지 않는 제스처 목록을 조회할 수 있다")
    void findNotUseGesture_Success() {
        // given
        int mappingId = 1;
        when(gestureMapper.findNotUseMapping(mappingId)).thenReturn(mockGestureList);

        // when
        List<GestureResponse> result = gestureService.findNotUseGesture(mappingId);

        // then
        assertThat(result).isNotNull();
        assertThat(result).hasSize(3);
        assertThat(result.get(0).getGestureId()).isEqualTo(1L);
        assertThat(result.get(0).getName()).isEqualTo("손 펴기");
        assertThat(result.get(0).getDescription()).isEqualTo("손을 활짝 펴는 제스처");

        verify(gestureMapper, times(1)).findNotUseMapping(mappingId);
    }

    @Test
    @DisplayName("모든 제스처가 사용 중인 경우 빈 리스트를 반환한다")
    void findNotUseGesture_EmptyList() {
        // given
        int mappingId = 1;
        when(gestureMapper.findNotUseMapping(mappingId)).thenReturn(Arrays.asList());

        // when
        List<GestureResponse> result = gestureService.findNotUseGesture(mappingId);

        // then
        assertThat(result).isNotNull();
        assertThat(result).isEmpty();

        verify(gestureMapper, times(1)).findNotUseMapping(mappingId);
    }

    @Test
    @DisplayName("존재하지 않는 프리셋 ID로 조회 시 빈 리스트를 반환한다")
    void findNotUseGesture_NonExistentMapping() {
        // given
        int nonExistentMappingId = 999;
        when(gestureMapper.findNotUseMapping(nonExistentMappingId)).thenReturn(Arrays.asList());

        // when
        List<GestureResponse> result = gestureService.findNotUseGesture(nonExistentMappingId);

        // then
        assertThat(result).isNotNull();
        assertThat(result).isEmpty();

        verify(gestureMapper, times(1)).findNotUseMapping(nonExistentMappingId);
    }

    @Test
    @DisplayName("단일 제스처만 사용 가능한 경우를 확인한다")
    void findNotUseGesture_SingleGesture() {
        // given
        int mappingId = 1;
        List<GestureResponse> singleGesture = Arrays.asList(
                GestureResponse.builder()
                        .gestureId(1L)
                        .name("손 펴기")
                        .description("손을 활짝 펴는 제스처")
                        .build()
        );
        when(gestureMapper.findNotUseMapping(mappingId)).thenReturn(singleGesture);

        // when
        List<GestureResponse> result = gestureService.findNotUseGesture(mappingId);

        // then
        assertThat(result).hasSize(1);
        assertThat(result.get(0).getGestureId()).isEqualTo(1L);
        assertThat(result.get(0).getName()).isEqualTo("손 펴기");
        assertThat(result.get(0).getDescription()).isEqualTo("손을 활짝 펴는 제스처");

        verify(gestureMapper, times(1)).findNotUseMapping(mappingId);
    }

    @Test
    @DisplayName("설명이 없는 제스처도 정상적으로 조회된다")
    void findNotUseGesture_NoDescription() {
        // given
        int mappingId = 1;
        List<GestureResponse> gestureWithoutDesc = Arrays.asList(
                GestureResponse.builder()
                        .gestureId(1L)
                        .name("손 펴기")
                        .description(null)
                        .build()
        );
        when(gestureMapper.findNotUseMapping(mappingId)).thenReturn(gestureWithoutDesc);

        // when
        List<GestureResponse> result = gestureService.findNotUseGesture(mappingId);

        // then
        assertThat(result).hasSize(1);
        assertThat(result.get(0).getDescription()).isNull();

        verify(gestureMapper, times(1)).findNotUseMapping(mappingId);
    }
}
