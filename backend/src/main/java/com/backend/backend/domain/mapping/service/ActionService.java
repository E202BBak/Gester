package com.backend.backend.domain.mapping.service;

import com.backend.backend.domain.mapping.dto.ActionResponse;
import com.backend.backend.domain.mapping.mapper.ActionMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ActionService {
    private final ActionMapper actionMapper;

    //기능 선택 화면 - 프리셋 내부에 선택되지 않은 기능 목록
    public List<ActionResponse> findNotUseAction(int mappingId){
        return actionMapper.findNotUseMapping(mappingId);
    }
}
