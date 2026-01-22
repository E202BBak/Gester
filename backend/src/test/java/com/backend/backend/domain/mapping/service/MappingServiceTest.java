package com.backend.backend.domain.mapping.service;

import com.backend.backend.domain.mapping.dto.MappingListResponse;
import com.backend.backend.domain.mapping.mapper.MappingMapper;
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
@DisplayName("MappingService 테스트")
class MappingServiceTest {

    @Mock
    private MappingMapper mappingMapper;

    @InjectMocks
    private MappingService mappingService;

    private List<MappingListResponse> mockMappingList;

    @BeforeEach
    void setUp() {
        mockMappingList = Arrays.asList(
                MappingListResponse.builder()
                        .presetId(1L)
                        .title("발표 모드")
                        .isRepresentative(true)
                        .gestureCount(3)
                        .build(),
                MappingListResponse.builder()
                        .presetId(2L)
                        .title("유튜브")
                        .isRepresentative(false)
                        .gestureCount(0)
                        .build()
        );
    }

    @Test
    @DisplayName("사용자의 프리셋 목록을 조회할 수 있다")
    void userMappingList_Success() {
        // given
        int accountId = 1;
        when(mappingMapper.findUserMappingList(accountId)).thenReturn(mockMappingList);

        // when
        List<MappingListResponse> result = mappingService.userMappingList(accountId);

        // then
        assertThat(result).isNotNull();
        assertThat(result).hasSize(2);
        assertThat(result.get(0).getPresetId()).isEqualTo(1L);
        assertThat(result.get(0).getTitle()).isEqualTo("발표 모드");
        assertThat(result.get(0).getIsRepresentative()).isTrue();
        assertThat(result.get(0).getGestureCount()).isEqualTo(3);

        verify(mappingMapper, times(1)).findUserMappingList(accountId);
    }

    @Test
    @DisplayName("프리셋이 없는 경우 빈 리스트를 반환한다")
    void userMappingList_EmptyList() {
        // given
        int accountId = 999;
        when(mappingMapper.findUserMappingList(accountId)).thenReturn(Arrays.asList());

        // when
        List<MappingListResponse> result = mappingService.userMappingList(accountId);

        // then
        assertThat(result).isNotNull();
        assertThat(result).isEmpty();

        verify(mappingMapper, times(1)).findUserMappingList(accountId);
    }

    @Test
    @DisplayName("대표 프리셋이 여러 개 있을 수 있다")
    void userMappingList_MultipleRepresentative() {
        // given
        int accountId = 1;
        List<MappingListResponse> multipleRepresentative = Arrays.asList(
                MappingListResponse.builder()
                        .presetId(1L)
                        .title("프리셋1")
                        .isRepresentative(true)
                        .gestureCount(2)
                        .build(),
                MappingListResponse.builder()
                        .presetId(2L)
                        .title("프리셋2")
                        .isRepresentative(true)
                        .gestureCount(3)
                        .build()
        );
        when(mappingMapper.findUserMappingList(accountId)).thenReturn(multipleRepresentative);

        // when
        List<MappingListResponse> result = mappingService.userMappingList(accountId);

        // then
        assertThat(result).hasSize(2);
        assertThat(result).allMatch(MappingListResponse::getIsRepresentative);

        verify(mappingMapper, times(1)).findUserMappingList(accountId);
    }
}
