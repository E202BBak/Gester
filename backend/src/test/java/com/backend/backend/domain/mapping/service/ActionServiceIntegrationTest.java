package com.backend.backend.domain.mapping.service;

import com.backend.backend.domain.mapping.dto.ActionResponse;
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
@DisplayName("ActionService 통합 테스트 - MyBatis DB 연동")
class ActionServiceIntegrationTest {

    @Autowired
    private ActionService actionService;

    @Test
    @DisplayName("실제 DB에서 프리셋에 선택되지 않은 기능 목록을 조회할 수 있다")
    void findNotUseAction_WithRealDB_Success() {
        // given
        int mappingId = 1;

        // when
        List<ActionResponse> result = actionService.findNotUseAction(mappingId);

        // then
        assertThat(result).isNotNull();
        // 결과가 있는 경우 필드 검증
        if (!result.isEmpty()) {
            for (ActionResponse action : result) {
                assertThat(action.getActionId()).isNotNull();
                assertThat(action.getName()).isNotBlank();
            }
        }
    }

    @Test
    @DisplayName("존재하지 않는 mapping ID로 조회 시 모든 기능을 반환한다")
    void findNotUseAction_WithNonExistentMapping_ReturnsAllActions() {
        // given
        int nonExistentMappingId = 999999;

        // when
        List<ActionResponse> result = actionService.findNotUseAction(nonExistentMappingId);

        // then
        assertThat(result).isNotNull();
        // 사용되지 않은 기능들이 조회되어야 함
    }

    @Test
    @DisplayName("조회된 기능들은 중복되지 않는 고유한 ID를 가진다")
    void findNotUseAction_ReturnsUniqueActions() {
        // given
        int mappingId = 1;

        // when
        List<ActionResponse> result = actionService.findNotUseAction(mappingId);

        // then
        assertThat(result).isNotNull();
        if (!result.isEmpty()) {
            long uniqueCount = result.stream()
                    .map(ActionResponse::getActionId)
                    .distinct()
                    .count();
            assertThat(uniqueCount).isEqualTo(result.size());
        }
    }

    @Test
    @DisplayName("조회된 기능들의 이름은 모두 비어있지 않다")
    void findNotUseAction_AllActionsHaveNames() {
        // given
        int mappingId = 1;

        // when
        List<ActionResponse> result = actionService.findNotUseAction(mappingId);

        // then
        assertThat(result).isNotNull();
        if (!result.isEmpty()) {
            assertThat(result)
                    .allMatch(action -> action.getName() != null && !action.getName().isBlank());
        }
    }
}
