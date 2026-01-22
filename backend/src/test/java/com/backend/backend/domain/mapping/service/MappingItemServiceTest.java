package com.backend.backend.domain.mapping.service;

import com.backend.backend.domain.mapping.dto.MappingItemUpdateRequest;
import com.backend.backend.domain.mapping.mapper.MappingItemMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("MappingItemService 테스트")
class MappingItemServiceTest {

    @Mock
    private MappingItemMapper itemMapper;

    @InjectMocks
    private MappingItemService mappingItemService;

    @Test
    @DisplayName("매핑 아이템을 삭제할 수 있다")
    void deleteMappingItem_Success() {
        // given
        int itemId = 1;
        when(itemMapper.deleteItem(itemId)).thenReturn(1);

        // when
        int result = mappingItemService.deleteMappingItem(itemId);

        // then
        assertThat(result).isEqualTo(1);
        verify(itemMapper, times(1)).deleteItem(itemId);
    }

    @Test
    @DisplayName("존재하지 않는 매핑 아이템 삭제 시 0을 반환한다")
    void deleteMappingItem_NotFound() {
        // given
        int nonExistentItemId = 999;
        when(itemMapper.deleteItem(nonExistentItemId)).thenReturn(0);

        // when
        int result = mappingItemService.deleteMappingItem(nonExistentItemId);

        // then
        assertThat(result).isEqualTo(0);
        verify(itemMapper, times(1)).deleteItem(nonExistentItemId);
    }

    @Test
    @DisplayName("매핑 아이템을 수정할 수 있다")
    void changeMappingItem_Success() {
        // given
        MappingItemUpdateRequest request = MappingItemUpdateRequest.builder()
                .mappingId(501L)
                .actionId(1L)
                .gestureId(5L)
                .build();
        when(itemMapper.changeItem(501, 5, 1)).thenReturn(1);

        // when
        int result = mappingItemService.changeMappingItem(request);

        // then
        assertThat(result).isEqualTo(1);
        verify(itemMapper, times(1)).changeItem(501, 5, 1);
    }

    @Test
    @DisplayName("존재하지 않는 매핑 아이템 수정 시 0을 반환한다")
    void changeMappingItem_NotFound() {
        // given
        MappingItemUpdateRequest request = MappingItemUpdateRequest.builder()
                .mappingId(999L)
                .actionId(1L)
                .gestureId(5L)
                .build();
        when(itemMapper.changeItem(999, 5, 1)).thenReturn(0);

        // when
        int result = mappingItemService.changeMappingItem(request);

        // then
        assertThat(result).isEqualTo(0);
        verify(itemMapper, times(1)).changeItem(999, 5, 1);
    }

    @Test
    @DisplayName("제스처만 변경할 수 있다")
    void changeMappingItem_GestureOnly() {
        // given
        MappingItemUpdateRequest request = MappingItemUpdateRequest.builder()
                .mappingId(501L)
                .actionId(1L)
                .gestureId(10L)
                .build();
        when(itemMapper.changeItem(501, 10, 1)).thenReturn(1);

        // when
        int result = mappingItemService.changeMappingItem(request);

        // then
        assertThat(result).isEqualTo(1);
        verify(itemMapper, times(1)).changeItem(501, 10, 1);
    }

    @Test
    @DisplayName("액션만 변경할 수 있다")
    void changeMappingItem_ActionOnly() {
        // given
        MappingItemUpdateRequest request = MappingItemUpdateRequest.builder()
                .mappingId(501L)
                .actionId(20L)
                .gestureId(5L)
                .build();
        when(itemMapper.changeItem(501, 5, 20)).thenReturn(1);

        // when
        int result = mappingItemService.changeMappingItem(request);

        // then
        assertThat(result).isEqualTo(1);
        verify(itemMapper, times(1)).changeItem(501, 5, 20);
    }

    @Test
    @DisplayName("제스처와 액션을 동시에 변경할 수 있다")
    void changeMappingItem_BothGestureAndAction() {
        // given
        MappingItemUpdateRequest request = MappingItemUpdateRequest.builder()
                .mappingId(501L)
                .actionId(25L)
                .gestureId(15L)
                .build();
        when(itemMapper.changeItem(501, 15, 25)).thenReturn(1);

        // when
        int result = mappingItemService.changeMappingItem(request);

        // then
        assertThat(result).isEqualTo(1);
        verify(itemMapper, times(1)).changeItem(501, 15, 25);
    }
}
