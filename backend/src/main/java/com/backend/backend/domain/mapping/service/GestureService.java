package com.backend.backend.domain.mapping.service;

import com.backend.backend.domain.mapping.dto.GestureResponse;
import com.backend.backend.domain.mapping.mapper.GestureMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class GestureService {
    private final GestureMapper gestureMapper;

    //제스처 선택 화면 - 프리셋 내부에 선택되지 않은 제스처 목록
    public List<GestureResponse> findNotUseGesture(int mappingId){
        return gestureMapper.findNotUseMapping(mappingId);
    }

}
