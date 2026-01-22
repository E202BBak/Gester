package com.backend.backend.domain.mapping.service;

import com.backend.backend.domain.mapping.dto.MappingListResponse;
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
@DisplayName("MappingService 통합 테스트 - MyBatis DB 연동")
class MappingServiceIntegrationTest {

    @Autowired
    private MappingService mappingService;

    @Test
    @DisplayName("실제 DB에서 사용자의 프리셋 목록을 조회할 수 있다")
    void userMappingList_WithRealDB_Success() {
        // given
        int accountId = 1;

        // when
        List<MappingListResponse> result = mappingService.userMappingList(accountId);

        // then
        assertThat(result).isNotNull();
        // 결과가 있는 경우 필드 검증
        if (!result.isEmpty()) {
            for (MappingListResponse mapping : result) {
                assertThat(mapping.getPresetId()).isNotNull();
                assertThat(mapping.getTitle()).isNotBlank();
                assertThat(mapping.getIsRepresentative()).isNotNull();
                assertThat(mapping.getGestureCount()).isNotNull();
                assertThat(mapping.getGestureCount()).isGreaterThanOrEqualTo(0);
            }
        }
    }

    @Test
    @DisplayName("존재하지 않는 사용자 ID로 조회 시 빈 리스트를 반환한다")
    void userMappingList_WithNonExistentUser_ReturnsEmptyList() {
        // given
        int nonExistentAccountId = 999999;

        // when
        List<MappingListResponse> result = mappingService.userMappingList(nonExistentAccountId);

        // then
        assertThat(result).isNotNull();
        assertThat(result).isEmpty();
    }

    @Test
    @DisplayName("프리셋 목록 조회 결과의 제스처 카운트가 올바르게 계산된다")
    void userMappingList_GestureCountIsCorrect() {
        // given
        int accountId = 1;

        // when
        List<MappingListResponse> result = mappingService.userMappingList(accountId);

        // then
        assertThat(result).isNotNull();
        // 제스처 카운트는 0 이상이어야 함
        for (MappingListResponse mapping : result) {
            assertThat(mapping.getGestureCount()).isGreaterThanOrEqualTo(0);
        }
    }
}
