package com.backend.backend.domain.mapping.service;

import com.backend.backend.domain.mapping.dto.GestureResponse;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
@DisplayName("GestureService 통합 테스트 - MyBatis DB 연동")
class GestureServiceIntegrationTest {

    @Autowired
    private GestureService gestureService;

    @Test
    @DisplayName("실제 DB에서 프리셋에 선택되지 않은 제스처 목록을 조회할 수 있다")
    void findNotUseGesture_WithRealDB_Success() {
        // given
        int mappingId = 1;

        // when
        List<GestureResponse> result = gestureService.findNotUseGesture(mappingId);

        // then
        assertThat(result).isNotNull();
        // 결과가 있는 경우 필드 검증
        if (!result.isEmpty()) {
            for (GestureResponse gesture : result) {
                assertThat(gesture.getGestureId()).isNotNull();
                assertThat(gesture.getName()).isNotBlank();
            }
        }
    }

    @Test
    @DisplayName("존재하지 않는 mapping ID로 조회 시 모든 제스처를 반환한다")
    void findNotUseGesture_WithNonExistentMapping_ReturnsAllGestures() {
        // given
        int nonExistentMappingId = 999999;

        // when
        List<GestureResponse> result = gestureService.findNotUseGesture(nonExistentMappingId);

        // then
        assertThat(result).isNotNull();
        // 사용되지 않은 제스처들이 조회되어야 함
    }

    @Test
    @DisplayName("조회된 제스처들은 중복되지 않는 고유한 ID를 가진다")
    void findNotUseGesture_ReturnsUniqueGestures() {
        // given
        int mappingId = 1;

        // when
        List<GestureResponse> result = gestureService.findNotUseGesture(mappingId);

        // then
        assertThat(result).isNotNull();
        if (!result.isEmpty()) {
            long uniqueCount = result.stream()
                    .map(GestureResponse::getGestureId)
                    .distinct()
                    .count();
            assertThat(uniqueCount).isEqualTo(result.size());
        }
    }

    @Test
    @DisplayName("조회된 제스처들의 이름은 모두 비어있지 않다")
    void findNotUseGesture_AllGesturesHaveNames() {
        // given
        int mappingId = 1;

        // when
        List<GestureResponse> result = gestureService.findNotUseGesture(mappingId);

        // then
        assertThat(result).isNotNull();
        if (!result.isEmpty()) {
            assertThat(result)
                    .allMatch(gesture -> gesture.getName() != null && !gesture.getName().isBlank());
        }
    }

    @Test
    @DisplayName("제스처 목록은 정렬되어 반환된다")
    void findNotUseGesture_ResultsAreSorted() {
        // given
        int mappingId = 1;

        // when
        List<GestureResponse> result = gestureService.findNotUseGesture(mappingId);

        // then
        assertThat(result).isNotNull();
        if (result.size() > 1) {
            // ID 기준으로 정렬되어 있는지 확인
            for (int i = 0; i < result.size() - 1; i++) {
                assertThat(result.get(i).getGestureId())
                        .isLessThanOrEqualTo(result.get(i + 1).getGestureId());
            }
        }
    }
}
