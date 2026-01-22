package com.backend.backend.domain.mapping.service;

import com.backend.backend.domain.mapping.dto.ActionResponse;
import com.backend.backend.domain.mapping.mapper.ActionMapper;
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
@DisplayName("ActionService 테스트")
class ActionServiceTest {

    @Mock
    private ActionMapper actionMapper;

    @InjectMocks
    private ActionService actionService;

    private List<ActionResponse> mockActionList;

    @BeforeEach
    void setUp() {
        mockActionList = Arrays.asList(
                ActionResponse.builder()
                        .actionId(1L)
                        .name("볼륨 업")
                        .build(),
                ActionResponse.builder()
                        .actionId(2L)
                        .name("볼륨 다운")
                        .build(),
                ActionResponse.builder()
                        .actionId(3L)
                        .name("다음 슬라이드")
                        .build()
        );
    }

    @Test
    @DisplayName("프리셋에서 사용하지 않는 기능 목록을 조회할 수 있다")
    void findNotUseAction_Success() {
        // given
        int mappingId = 1;
        when(actionMapper.findNotUseMapping(mappingId)).thenReturn(mockActionList);

        // when
        List<ActionResponse> result = actionService.findNotUseAction(mappingId);

        // then
        assertThat(result).isNotNull();
        assertThat(result).hasSize(3);
        assertThat(result.get(0).getActionId()).isEqualTo(1L);
        assertThat(result.get(0).getName()).isEqualTo("볼륨 업");

        verify(actionMapper, times(1)).findNotUseMapping(mappingId);
    }

    @Test
    @DisplayName("모든 기능이 사용 중인 경우 빈 리스트를 반환한다")
    void findNotUseAction_EmptyList() {
        // given
        int mappingId = 1;
        when(actionMapper.findNotUseMapping(mappingId)).thenReturn(Arrays.asList());

        // when
        List<ActionResponse> result = actionService.findNotUseAction(mappingId);

        // then
        assertThat(result).isNotNull();
        assertThat(result).isEmpty();

        verify(actionMapper, times(1)).findNotUseMapping(mappingId);
    }

    @Test
    @DisplayName("존재하지 않는 프리셋 ID로 조회 시 빈 리스트를 반환한다")
    void findNotUseAction_NonExistentMapping() {
        // given
        int nonExistentMappingId = 999;
        when(actionMapper.findNotUseMapping(nonExistentMappingId)).thenReturn(Arrays.asList());

        // when
        List<ActionResponse> result = actionService.findNotUseAction(nonExistentMappingId);

        // then
        assertThat(result).isNotNull();
        assertThat(result).isEmpty();

        verify(actionMapper, times(1)).findNotUseMapping(nonExistentMappingId);
    }

    @Test
    @DisplayName("단일 기능만 사용 가능한 경우를 확인한다")
    void findNotUseAction_SingleAction() {
        // given
        int mappingId = 1;
        List<ActionResponse> singleAction = Arrays.asList(
                ActionResponse.builder()
                        .actionId(1L)
                        .name("볼륨 업")
                        .build()
        );
        when(actionMapper.findNotUseMapping(mappingId)).thenReturn(singleAction);

        // when
        List<ActionResponse> result = actionService.findNotUseAction(mappingId);

        // then
        assertThat(result).hasSize(1);
        assertThat(result.get(0).getActionId()).isEqualTo(1L);
        assertThat(result.get(0).getName()).isEqualTo("볼륨 업");

        verify(actionMapper, times(1)).findNotUseMapping(mappingId);
    }
}
